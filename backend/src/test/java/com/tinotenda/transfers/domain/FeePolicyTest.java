package com.tinotenda.transfers.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class FeePolicyTest {

    private final FeePolicy policy = new FeePolicy();

    @ParameterizedTest
    @CsvSource({
            "10.00, 2.00",
            "50.00, 2.00",
            "66.67, 2.00",
            "100.00, 3.00",
            "1000.00, 30.00"
    })
    void calculatesFeeForBriefCases(String amount, String expectedFee) {
        BigDecimal fee = policy.feeFor(new BigDecimal(amount));
        assertThat(fee).isEqualTo(new BigDecimal(expectedFee));
    }

    @Test
    void calculatesTotalForHundred() {
        BigDecimal total = policy.totalFor(new BigDecimal("100.00"));
        assertThat(total).isEqualTo(new BigDecimal("103.00"));
    }
}
