package com.tinotenda.transfers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class TransferApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withInitScripts("db/schema.sql", "db/seed.sql");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createValidTransferReturns201WithLocationAndComputedAmounts() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 1, "recipientId": 1, "amount": 100.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/transfers/\\d+")))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.fee").value(new BigDecimal("3.0")))
                .andExpect(jsonPath("$.total").value(new BigDecimal("103.0")));
    }

    @Test
    void createTransferAtMinimumFeeBoundaryAppliesTwoDollarMinimum() throws Exception {
        MvcResult result = mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 1, "recipientId": 1, "amount": 66.67}
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(new BigDecimal(body.get("fee").asText())).isEqualByComparingTo("2.00");
        assertThat(new BigDecimal(body.get("total").asText())).isEqualByComparingTo("68.67");
    }

    @Test
    void createTransferBelowMinimumReturns400WithBoundsDetail() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 1, "recipientId": 1, "amount": 9.99}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("between 10.00 and 1000.00")));
    }

    @Test
    void createTransferAboveMaximumReturns400() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 1, "recipientId": 1, "amount": 1000.01}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithMissingAmountOrMalformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 1, "recipientId": 1}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not valid json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithUnownedRecipientOrUnknownCustomerReturns400() throws Exception {
        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 2, "recipientId": 1, "amount": 50.00}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": 9999, "recipientId": 1, "amount": 50.00}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTransferHandlesFoundMissingAndNonNumericId() throws Exception {
        long createdId = createPendingTransfer(1L, 1L, "40.00");

        mockMvc.perform(get("/transfers/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId));

        mockMvc.perform(get("/transfers/999999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/transfers/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelTransfersHandlesPendingConflictAndNotFound() throws Exception {
        long createdId = createPendingTransfer(1L, 2L, "55.00");

        mockMvc.perform(patch("/transfers/{id}/cancel", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        mockMvc.perform(patch("/transfers/{id}/cancel", createdId))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/transfers/999999/cancel"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listCustomerTransfersOrdersNewestFirstAndFiltersAndValidates() throws Exception {
        MvcResult allResult = mockMvc.perform(get("/customers/3/transfers"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode rows = objectMapper.readTree(allResult.getResponse().getContentAsString());
        assertThat(rows.size()).isGreaterThanOrEqualTo(4);
        List<Instant> timestamps = new ArrayList<>();
        for (JsonNode row : rows) {
            timestamps.add(Instant.parse(row.get("createdAt").asText()));
        }
        for (int i = 1; i < timestamps.size(); i++) {
            assertThat(timestamps.get(i)).isBeforeOrEqualTo(timestamps.get(i - 1));
        }

        MvcResult pendingResult = mockMvc.perform(get("/customers/3/transfers").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode pendingRows = objectMapper.readTree(pendingResult.getResponse().getContentAsString());
        assertThat(pendingRows).isNotEmpty();
        for (JsonNode row : pendingRows) {
            assertThat(row.get("status").asText()).isEqualTo("PENDING");
        }

        mockMvc.perform(get("/customers/3/transfers").param("status", "NOPE"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/customers/9999/transfers"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/customers/4/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void healthReturnsOkAgainstRealDatabase() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    private long createPendingTransfer(long customerId, long recipientId, String amount) throws Exception {
        MvcResult result = mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"customerId": %d, "recipientId": %d, "amount": %s}
                                """.formatted(customerId, recipientId, amount)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
