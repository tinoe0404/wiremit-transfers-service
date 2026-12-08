package com.tinotenda.transfers.transfer;

import com.tinotenda.transfers.domain.Transfer;
import com.tinotenda.transfers.domain.TransferStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcTransferRepository implements TransferRepository {

    private static final String COLUMNS =
            "id, customer_id, recipient_id, amount, fee, total, status, created_at";

    private static final RowMapper<Transfer> TRANSFER_ROW_MAPPER = (rs, rowNum) -> new Transfer(
            rs.getLong("id"),
            rs.getLong("customer_id"),
            rs.getLong("recipient_id"),
            rs.getBigDecimal("amount"),
            rs.getBigDecimal("fee"),
            rs.getBigDecimal("total"),
            TransferStatus.parse(rs.getString("status")),
            rs.getObject("created_at", OffsetDateTime.class).toInstant()
    );

    private final JdbcClient jdbc;

    public JdbcTransferRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Transfer save(Transfer draft) {
        return jdbc.sql("""
                        INSERT INTO transfers (customer_id, recipient_id, amount, fee, total, status)
                        VALUES (:customerId, :recipientId, :amount, :fee, :total, :status)
                        RETURNING\s""" + COLUMNS)
                .param("customerId", draft.customerId())
                .param("recipientId", draft.recipientId())
                .param("amount", draft.amount())
                .param("fee", draft.fee())
                .param("total", draft.total())
                .param("status", draft.status().name())
                .query(TRANSFER_ROW_MAPPER)
                .single();
    }

    @Override
    public Optional<Transfer> findById(long id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM transfers WHERE id = :id")
                .param("id", id)
                .query(TRANSFER_ROW_MAPPER)
                .optional();
    }

    @Override
    public List<Transfer> findByCustomer(long customerId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM transfers WHERE customer_id = :customerId ORDER BY created_at DESC, id DESC")
                .param("customerId", customerId)
                .query(TRANSFER_ROW_MAPPER)
                .list();
    }

    @Override
    public List<Transfer> findByCustomerAndStatus(long customerId, TransferStatus status) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM transfers WHERE customer_id = :customerId AND status = :status ORDER BY created_at DESC, id DESC")
                .param("customerId", customerId)
                .param("status", status.name())
                .query(TRANSFER_ROW_MAPPER)
                .list();
    }

    @Override
    public Optional<Transfer> cancelIfPending(long id) {
        // Single atomic UPDATE avoids check-then-act races on concurrent cancellations.
        return jdbc.sql("UPDATE transfers SET status = 'CANCELLED' WHERE id = :id AND status = 'PENDING' RETURNING " + COLUMNS)
                .param("id", id)
                .query(TRANSFER_ROW_MAPPER)
                .optional();
    }
}
