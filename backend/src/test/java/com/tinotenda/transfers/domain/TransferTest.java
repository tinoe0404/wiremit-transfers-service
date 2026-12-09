package com.tinotenda.transfers.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransferTest {

    private final FeePolicy policy = new FeePolicy();

    @ParameterizedTest
    @CsvSource({
            "100.00, 3.00, 103.00",
            "66.67, 2.00, 68.67"
    })
    void newPendingCalculatesFeeAndTotalWithPendingStatus(String amount, String expectedFee, String expectedTotal) {
        Transfer transfer = Transfer.newPending(1L, 2L, new BigDecimal(amount), policy);

        assertThat(transfer.id()).isNull();
        assertThat(transfer.customerId()).isEqualTo(1L);
        assertThat(transfer.recipientId()).isEqualTo(2L);
        assertThat(transfer.amount()).isEqualTo(new BigDecimal(amount));
        assertThat(transfer.fee()).isEqualTo(new BigDecimal(expectedFee));
        assertThat(transfer.total()).isEqualTo(new BigDecimal(expectedTotal));
        assertThat(transfer.status()).isEqualTo(TransferStatus.PENDING);
        assertThat(transfer.createdAt()).isNull();
    }

    @Test
    void newPendingRejectsOutOfRangeAmount() {
        assertThatThrownBy(() -> Transfer.newPending(1L, 2L, new BigDecimal("9.99"), policy))
                .isInstanceOf(InvalidTransferException.class);
    }
}
