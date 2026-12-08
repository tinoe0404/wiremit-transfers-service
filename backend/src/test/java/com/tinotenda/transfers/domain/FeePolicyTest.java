package com.tinotenda.transfers.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeePolicyTest {

    private final FeePolicy policy = new FeePolicy();

    @ParameterizedTest
    @CsvSource({
            "10.00, 2.00",
            "50.00, 2.00",
            "66.67, 2.00",
            "100.00, 3.00",
            "1000.00, 30.00",
            "83.33, 2.50",
            "100.50, 3.02",
            "99.99, 3.00"
    })
    void calculatesFeeForBriefAndBoundaryCases(String amount, String expectedFee) {
        BigDecimal fee = policy.feeFor(new BigDecimal(amount));
        assertThat(fee).isEqualTo(new BigDecimal(expectedFee));
    }

    @ParameterizedTest
    @CsvSource({
            "100.00, 103.00",
            "66.67, 68.67"
    })
    void calculatesTotalAmountPlusFee(String amount, String expectedTotal) {
        BigDecimal total = policy.totalFor(new BigDecimal(amount));
        assertThat(total).isEqualTo(new BigDecimal(expectedTotal));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"9.99", "1000.01", "0", "-50.00", "10.123"})
    void rejectsInvalidAmounts(String rawAmount) {
        BigDecimal amount = rawAmount == null ? null : new BigDecimal(rawAmount);
        assertThatThrownBy(() -> policy.feeFor(amount))
                .isInstanceOf(InvalidTransferException.class);
    }

    @Test
    void rangeErrorMessageStatesBounds() {
        assertThatThrownBy(() -> policy.feeFor(new BigDecimal("9.99")))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("between 10.00 and 1000.00");
    }
}
