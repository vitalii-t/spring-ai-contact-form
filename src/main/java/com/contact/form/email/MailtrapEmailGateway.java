package com.contact.form.email;

import com.contact.form.config.MailtrapProperties;
import io.mailtrap.client.MailtrapClient;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MailtrapEmailGateway implements EmailGateway {

    private static final String AUTO_REPLY_CATEGORY = "auto-reply";

    private final MailtrapClient mailtrapClient;
    private final MailtrapProperties properties;

    public MailtrapEmailGateway(MailtrapClient mailtrapClient, MailtrapProperties properties) {
        this.mailtrapClient = mailtrapClient;
        this.properties = properties;
    }

    @Override
    public void sendNotification(NotificationEmail notificationEmail) {
        String category = notificationEmail.classification().category().value();
        String urgencyPrefix = notificationEmail.classification().urgency().value().equals("high") ? "[URGENT] " : "";
        String subject = urgencyPrefix + "[" + category + "] Contact form: " + notificationEmail.subject();

        MailtrapMail mail = MailtrapMail.builder()
            .category(category)
            .from(new Address(properties.senderName(), properties.senderEmail()))
            .to(List.of(new Address(notificationEmail.recipientEmail())))
            .replyTo(new Address(notificationEmail.senderName(), notificationEmail.senderEmail()))
            .subject(subject)
            .text(notificationText(notificationEmail))
            .html(notificationHtml(notificationEmail))
            .build();

        mail.getHeaders().put("X-MT-Category", category);
        mailtrapClient.send(mail);
    }

    @Override
    public void sendAutoReply(AutoReplyEmail autoReplyEmail) {
        MailtrapMail mail = MailtrapMail.builder()
            .category(AUTO_REPLY_CATEGORY)
            .from(new Address(properties.senderName(), properties.senderEmail()))
            .to(List.of(new Address(autoReplyEmail.recipientEmail())))
            .subject("We received your message")
            .text(autoReplyText(autoReplyEmail))
            .html(autoReplyHtml(autoReplyEmail))
            .build();

        mail.getHeaders().put("X-MT-Category", AUTO_REPLY_CATEGORY);
        mailtrapClient.send(mail);
    }

    private String notificationText(NotificationEmail email) {
        return """
            New contact form submission

            Classification: %s
            Urgency: %s
            Reason: %s

            From: %s <%s>
            Subject: %s

            Message:
            %s
            """.formatted(
            email.classification().category().value(),
            email.classification().urgency().value(),
            email.classification().reason(),
            email.senderName(),
            email.senderEmail(),
            email.subject(),
            email.message()
        );
    }

    private String notificationHtml(NotificationEmail email) {
        return """
            <html>
            <body style="font-family:Arial,sans-serif;color:#1f2937;line-height:1.5">
              <h2>New contact form submission</h2>
              <p><strong>Classification:</strong> %s<br>
              <strong>Urgency:</strong> %s<br>
              <strong>Reason:</strong> %s</p>
              <p><strong>From:</strong> %s &lt;%s&gt;<br>
              <strong>Subject:</strong> %s</p>
              <p><strong>Message</strong></p>
              <pre style="white-space:pre-wrap;font-family:inherit">%s</pre>
            </body>
            </html>
            """.formatted(
            email.classification().category().value(),
            email.classification().urgency().value(),
            email.classification().reason(),
            email.senderName(),
            email.senderEmail(),
            email.subject(),
            email.message()
        );
    }

    private String autoReplyText(AutoReplyEmail email) {
        return """
            Hi %s,

            Thanks for contacting us. We received your message and will get back to you soon.

            Regards,
            %s
            """.formatted(email.recipientName(), properties.senderName());
    }

    private String autoReplyHtml(AutoReplyEmail email) {
        return """
            <html>
            <body style="font-family:Arial,sans-serif;color:#1f2937;line-height:1.5">
              <p>Hi %s,</p>
              <p>Thanks for contacting us. We received your message and will get back to you soon.</p>
              <p>Regards,<br>%s</p>
            </body>
            </html>
            """.formatted(email.recipientName(), properties.senderName());
    }
}
