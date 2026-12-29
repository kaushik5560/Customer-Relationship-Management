package com.skybrisk.crm.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum LeadSource {
    REFERRAL,
    ADS,
    WEB;

    @JsonCreator
    public static LeadSource fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        return LeadSource.valueOf(normalized);
    }
}
