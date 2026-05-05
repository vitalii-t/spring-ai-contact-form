package com.contact.form.model;

public enum ContactCategory {
    SALES,
    SUPPORT,
    PARTNERSHIP,
    SPAM,
    OTHER;

    public static ContactCategory fromValue(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }

        try {
            return ContactCategory.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return OTHER;
        }
    }

    public String value() {
        return name().toLowerCase();
    }
}
