package com.tinotenda.transfers.domain;

import java.math.BigDecimal;

public final class FeePolicy {

    public static final BigDecimal RATE = new BigDecimal("0.03");
    public static final BigDecimal MIN_FEE = new BigDecimal("2.00");
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("10.00");
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("1000.00");

    public BigDecimal feeFor(BigDecimal amount) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public BigDecimal totalFor(BigDecimal amount) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
