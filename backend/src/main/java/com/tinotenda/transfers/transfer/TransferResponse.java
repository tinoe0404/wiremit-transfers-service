package com.tinotenda.transfers.transfer;

import com.tinotenda.transfers.domain.Transfer;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        Long id,
        long customerId,
        long recipientId,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        String status,
        Instant createdAt
) {

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.id(),
                transfer.customerId(),
                transfer.recipientId(),
                transfer.amount(),
                transfer.fee(),
                transfer.total(),
                transfer.status().name(),
                transfer.createdAt()
        );
    }
}
