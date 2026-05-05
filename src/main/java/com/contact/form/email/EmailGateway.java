package com.contact.form.email;

public interface EmailGateway {

    void sendNotification(NotificationEmail notificationEmail);

    void sendAutoReply(AutoReplyEmail autoReplyEmail);
}
