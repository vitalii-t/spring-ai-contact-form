package com.contact.form.config;

import com.contact.form.model.ContactCategory;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "contact")
public record ContactProperties(Routing routing) {

    public String routeFor(ContactCategory category) {
        return switch (category) {
            case SALES -> routing.sales();
            case SUPPORT -> routing.support();
            case PARTNERSHIP -> routing.partnership();
            case OTHER, SPAM -> routing.other();
        };
    }

    public record Routing(String sales, String support, String partnership, String other) {
    }
}
