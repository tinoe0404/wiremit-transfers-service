package com.tinotenda.transfers.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FeePolicy {

    public static final BigDecimal RATE = new BigDecimal("0.03");
    public static final BigDecimal MIN_FEE = new BigDecimal("2.00");
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("10.00");
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("1000.00");

    public BigDecimal feeFor(BigDecimal amount) {
        requireValid(amount);
        BigDecimal percentage = amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
        return percentage.max(MIN_FEE);
    }

    public BigDecimal totalFor(BigDecimal amount) {
        return amount.add(feeFor(amount));
    }

    private void requireValid(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidTransferException("Amount is required");
        }
        // Normalize trailing zeros (e.g. 10.500 -> 10.5) so scale reflects significant decimals.
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidTransferException("Amount must have at most 2 decimal places");
        }
        if (amount.compareTo(MIN_AMOUNT) < 0 || amount.compareTo(MAX_AMOUNT) > 0) {
            throw new InvalidTransferException("Amount must be between " + MIN_AMOUNT + " and " + MAX_AMOUNT);
        }
    }
}
