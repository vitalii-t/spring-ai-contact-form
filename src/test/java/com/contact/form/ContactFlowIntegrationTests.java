package com.contact.form;

import com.contact.form.email.AutoReplyEmail;
import com.contact.form.email.EmailGateway;
import com.contact.form.email.NotificationEmail;
import com.contact.form.model.ContactCategory;
import com.contact.form.model.ContactClassification;
import com.contact.form.model.UrgencyLevel;
import com.contact.form.service.ContactClassifier;
import com.contact.form.web.ContactFormRequest;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "ROUTE_SALES_EMAIL=sales@test.dev",
    "ROUTE_SUPPORT_EMAIL=support@test.dev",
    "ROUTE_PARTNERSHIP_EMAIL=partnerships@test.dev",
    "ROUTE_DEFAULT_EMAIL=info@test.dev"
})
class ContactFlowIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StubContactClassifier classifier;

    @Autowired
    private InMemoryEmailGateway emailGateway;

    @BeforeEach
    void setUp() {
        classifier.nextClassification = ContactClassification.fallback();
        emailGateway.clear();
    }

    @Test
    void nonSpamSubmissionRoutesNotificationAndSendsAutoReply() throws Exception {
        classifier.nextClassification = new ContactClassification(
            ContactCategory.SUPPORT,
            UrgencyLevel.HIGH,
            "Account issue from an active customer"
        );

        mockMvc.perform(post("/contact")
                .param("name", "Taylor")
                .param("email", "taylor@example.com")
                .param("subject", "Cannot log in")
                .param("message", "Our team is blocked by a login error."))
            .andExpect(status().is3xxRedirection());

        assertThat(emailGateway.requests()).containsExactly(
            "notification:support@test.dev:support",
            "auto-reply:taylor@example.com:auto-reply"
        );
    }

    @Test
    void spamSubmissionDoesNotSendEmails() throws Exception {
        classifier.nextClassification = new ContactClassification(
            ContactCategory.SPAM,
            UrgencyLevel.LOW,
            "Promotional spam"
        );

        mockMvc.perform(post("/contact")
                .param("name", "Spammer")
                .param("email", "spam@example.com")
                .param("subject", "Cheap watches")
                .param("message", "Buy cheap watches now"))
            .andExpect(status().is3xxRedirection());

        assertThat(emailGateway.requests()).isEmpty();
    }

    @Test
    void invalidSubmissionShowsValidationErrors() throws Exception {
        String html = mockMvc.perform(post("/contact")
                .param("name", "")
                .param("email", "not-an-email")
                .param("subject", "")
                .param("message", ""))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        assertThat(html).contains("must not be blank");
    }

    @TestConfiguration
    static class TestConfig {

        @Bean
        @Primary
        StubContactClassifier stubContactClassifier() {
            return new StubContactClassifier();
        }

        @Bean
        @Primary
        InMemoryEmailGateway inMemoryEmailGateway() {
            return new InMemoryEmailGateway();
        }
    }

    static class StubContactClassifier extends ContactClassifier {

        private ContactClassification nextClassification = ContactClassification.fallback();

        StubContactClassifier() {
            super(null);
        }

        @Override
        public ContactClassification classify(ContactFormRequest request) {
            return nextClassification;
        }
    }

    static class InMemoryEmailGateway implements EmailGateway {

        private final List<String> requests = new ArrayList<>();

        @Override
        public void sendNotification(NotificationEmail notificationEmail) {
            requests.add("notification:" + notificationEmail.recipientEmail() + ":" + notificationEmail.classification().category().value());
        }

        @Override
        public void sendAutoReply(AutoReplyEmail autoReplyEmail) {
            requests.add("auto-reply:" + autoReplyEmail.recipientEmail() + ":auto-reply");
        }

        List<String> requests() {
            return List.copyOf(requests);
        }

        void clear() {
            requests.clear();
        }
    }
}
