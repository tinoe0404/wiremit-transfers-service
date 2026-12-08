package com.tinotenda.transfers.transfer;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateTransferRequest(
        @NotNull(message = "customerId is required") Long customerId,
        @NotNull(message = "recipientId is required") Long recipientId,
        @NotNull(message = "amount is required") BigDecimal amount
) {
}
