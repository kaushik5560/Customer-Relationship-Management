package com.skybrisk.crm.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum TaskStatus {
    OPEN,
    IN_PROGRESS,
    COMPLETED;

    @JsonCreator
    public static TaskStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        return TaskStatus.valueOf(normalized);
    }
}
