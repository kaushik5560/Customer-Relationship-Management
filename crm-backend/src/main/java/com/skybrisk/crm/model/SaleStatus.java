package com.skybrisk.crm.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum SaleStatus {
    PROPOSAL,
    NEGOTIATION,
    CLOSED_WON,
    CLOSED_LOST;

    @JsonCreator
    public static SaleStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        return SaleStatus.valueOf(normalized);
    }
}
