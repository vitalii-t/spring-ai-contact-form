package com.contact.form.model;

public record ContactClassification(ContactCategory category, UrgencyLevel urgency, String reason) {

    public static ContactClassification fallback() {
        return new ContactClassification(ContactCategory.OTHER, UrgencyLevel.NORMAL, "Classification unavailable");
    }

    public static ContactClassification from(String category, String urgency, String reason) {
        String resolvedReason = (reason == null || reason.isBlank())
            ? "Unable to determine classification"
            : reason.trim();

        return new ContactClassification(
            ContactCategory.fromValue(category),
            UrgencyLevel.fromValue(urgency),
            resolvedReason
        );
    }

    public boolean isSpam() {
        return category == ContactCategory.SPAM;
    }
}
