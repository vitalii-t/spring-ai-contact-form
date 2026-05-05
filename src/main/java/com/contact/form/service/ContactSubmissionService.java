package com.contact.form.service;

import com.contact.form.config.ContactProperties;
import com.contact.form.email.AutoReplyEmail;
import com.contact.form.email.EmailGateway;
import com.contact.form.email.NotificationEmail;
import com.contact.form.model.ContactClassification;
import com.contact.form.web.ContactFormRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ContactSubmissionService {

    private static final Logger log = LoggerFactory.getLogger(ContactSubmissionService.class);

    private final ContactClassifier classifier;
    private final ContactProperties contactProperties;
    private final EmailGateway emailGateway;

    public ContactSubmissionService(ContactClassifier classifier, ContactProperties contactProperties, EmailGateway emailGateway) {
        this.classifier = classifier;
        this.contactProperties = contactProperties;
        this.emailGateway = emailGateway;
    }

    public ContactClassification submit(ContactFormRequest request) {
        ContactClassification classification = classifier.classify(request);

        log.info(
            "Contact form classified: from={}, category={}, urgency={}, reason={}",
            request.email(),
            classification.category().value(),
            classification.urgency().value(),
            classification.reason()
        );

        if (classification.isSpam()) {
            log.info("Spam submission logged without notifications: from={}, subject={}", request.email(), request.subject());
            return classification;
        }

        String recipient = contactProperties.routeFor(classification.category());

        try {
            emailGateway.sendNotification(new NotificationEmail(
                recipient,
                request.name(),
                request.email(),
                request.subject(),
                request.message(),
                classification
            ));
        } catch (Exception ex) {
            log.warn("Failed to send contact notification to {}", recipient, ex);
        }

        try {
            emailGateway.sendAutoReply(new AutoReplyEmail(request.email(), request.name()));
        } catch (Exception ex) {
            log.warn("Failed to send contact auto-reply to {}", request.email(), ex);
        }

        return classification;
    }
}
