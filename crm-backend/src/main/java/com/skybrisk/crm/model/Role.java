package com.skybrisk.crm.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Role {
    ADMIN,
    SALES;

    @JsonCreator
    public static Role fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        return switch (normalized) {
            case "ADMIN", "ROLE_ADMIN" -> ADMIN;
            case "SALES", "SALES_REP", "ROLE_SALES" -> SALES;
            default -> throw new IllegalArgumentException("Invalid role: " + value + ". Allowed values: ADMIN, SALES");
        };
    }
}
