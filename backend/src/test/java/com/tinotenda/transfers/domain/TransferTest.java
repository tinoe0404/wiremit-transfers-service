package com.tinotenda.transfers.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransferTest {

    private final FeePolicy policy = new FeePolicy();

    @Test
    void newPendingCalculatesFeeAndTotalWithPendingStatus() {
        Transfer transfer = Transfer.newPending(1L, 2L, new BigDecimal("100.00"), policy);

        assertThat(transfer.id()).isNull();
        assertThat(transfer.customerId()).isEqualTo(1L);
        assertThat(transfer.recipientId()).isEqualTo(2L);
        assertThat(transfer.amount()).isEqualTo(new BigDecimal("100.00"));
        assertThat(transfer.fee()).isEqualTo(new BigDecimal("3.00"));
        assertThat(transfer.total()).isEqualTo(new BigDecimal("103.00"));
        assertThat(transfer.status()).isEqualTo(TransferStatus.PENDING);
        assertThat(transfer.createdAt()).isNull();
    }

    @Test
    void newPendingRejectsOutOfRangeAmount() {
        assertThatThrownBy(() -> Transfer.newPending(1L, 2L, new BigDecimal("9.99"), policy))
                .isInstanceOf(InvalidTransferException.class);
    }
}
