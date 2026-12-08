package com.tinotenda.transfers.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Transfer(
        Long id,
        long customerId,
        long recipientId,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        TransferStatus status,
        Instant createdAt
) {

    public static Transfer newPending(long customerId, long recipientId, BigDecimal amount, FeePolicy policy) {
        BigDecimal fee = policy.feeFor(amount);
        BigDecimal total = amount.add(fee);
        return new Transfer(null, customerId, recipientId, amount, fee, total, TransferStatus.PENDING, null);
    }
}
