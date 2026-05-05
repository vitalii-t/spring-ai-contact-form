package com.contact.form.config;

import io.mailtrap.client.MailtrapClient;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({ContactProperties.class, MailtrapProperties.class})
public class AppConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }

    @Bean
    MailtrapClient mailtrapClient(MailtrapProperties properties) {
        MailtrapConfig.Builder builder = new MailtrapConfig.Builder()
            .token(properties.token());

        if (properties.sandbox()) {
            builder.sandbox(true);
            if (properties.inboxId() != null) {
                builder.inboxId(properties.inboxId());
            }
        }

        return MailtrapClientFactory.createMailtrapClient(builder.build());
    }
}
