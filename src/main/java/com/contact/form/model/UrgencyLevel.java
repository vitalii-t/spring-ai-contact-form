package com.contact.form.model;

public enum UrgencyLevel {
    HIGH,
    NORMAL,
    LOW;

    public static UrgencyLevel fromValue(String value) {
        if (value == null || value.isBlank()) {
            return NORMAL;
        }

        try {
            return UrgencyLevel.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return NORMAL;
        }
    }

    public String value() {
        return name().toLowerCase();
    }
}
