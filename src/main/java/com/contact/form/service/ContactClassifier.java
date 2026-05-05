package com.contact.form.service;

import com.contact.form.model.ContactClassification;
import com.contact.form.web.ContactFormRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ContactClassifier {

    private static final Logger log = LoggerFactory.getLogger(ContactClassifier.class);

    private static final String SYSTEM_PROMPT = """
        You classify business contact form submissions.

        Classify into exactly one category:
        - sales: pricing, demos, purchase intent, product questions from buyers
        - support: bugs, outages, account issues, how-to help from users
        - partnership: integrations, reseller requests, co-marketing, affiliate proposals
        - spam: irrelevant promotions, phishing, scams, gibberish
        - other: feedback, press, jobs, general inquiries

        Set urgency to:
        - high: production incidents, security issues, time-sensitive deals, angry customers
        - normal: standard business requests
        - low: casual feedback, compliments, non-urgent notes

        Keep the reason short and concrete.
        """;

    private final ChatClient chatClient;

    public ContactClassifier(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public ContactClassification classify(ContactFormRequest request) {
        try {
            ClassificationPayload payload = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(user -> user.text("""
                        Name: {name}
                        Email: {email}
                        Subject: {subject}
                        Message: {message}
                        """)
                    .param("name", request.name())
                    .param("email", request.email())
                    .param("subject", request.subject())
                    .param("message", request.message()))
                .call()
                .entity(ClassificationPayload.class);

            return ContactClassification.from(payload.category(), payload.urgency(), payload.reason());
        } catch (Exception ex) {
            log.warn("Anthropic classification failed for {}", request.email(), ex);
            return ContactClassification.fallback();
        }
    }

    record ClassificationPayload(String category, String urgency, String reason) {
    }
}
