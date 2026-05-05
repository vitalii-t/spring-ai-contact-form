package com.contact.form.email;

import com.contact.form.model.ContactClassification;

public record NotificationEmail(
    String recipientEmail,
    String senderName,
    String senderEmail,
    String subject,
    String message,
    ContactClassification classification
) {
}
