package com.tinotenda.transfers.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransferStatusTest {

    @Test
    void parsesLowercaseAndWhitespacePaddedStatuses() {
        assertThat(TransferStatus.parse("pending")).isEqualTo(TransferStatus.PENDING);
        assertThat(TransferStatus.parse(" PAID ")).isEqualTo(TransferStatus.PAID);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "UNKNOWN"})
    void rejectsNullBlankOrUnknownStatuses(String input) {
        assertThatThrownBy(() -> TransferStatus.parse(input))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessage("Invalid status '" + input + "'. Allowed values: PENDING, PAID, FAILED, CANCELLED");
    }
}
