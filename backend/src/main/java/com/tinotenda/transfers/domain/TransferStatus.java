package com.tinotenda.transfers.domain;

import java.util.Locale;

public enum TransferStatus {
    PENDING,
    PAID,
    FAILED,
    CANCELLED;

    public static TransferStatus parse(String text) {
        if (text == null || text.isBlank()) {
            throw invalidStatus(text);
        }
        try {
            return TransferStatus.valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw invalidStatus(text);
        }
    }

    private static InvalidTransferException invalidStatus(String text) {
        return new InvalidTransferException(
                "Invalid status '" + text + "'. Allowed values: PENDING, PAID, FAILED, CANCELLED"
        );
    }
}
