package com.skybrisk.crm.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum LeadStatus {
    NEW,
    CONTACTED,
    CONVERTED,
    LOST;

    @JsonCreator
    public static LeadStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        return LeadStatus.valueOf(normalized);
    }
}
