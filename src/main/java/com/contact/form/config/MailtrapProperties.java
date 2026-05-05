package com.contact.form.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mailtrap")
public record MailtrapProperties(
    String token,
    String senderEmail,
    String senderName,
    boolean sandbox,
    Long inboxId
) {
}
