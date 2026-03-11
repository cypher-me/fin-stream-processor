package com.financialclearing.notification.infrastructure.messaging.consumer;

import com.financialclearing.common.command.SendNotificationCommand;
import com.financialclearing.notification.application.service.NotificationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class NotificationCommandConsumer {

    private final NotificationService notificationService;

    public NotificationCommandConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Bean
    public Consumer<SendNotificationCommand> sendNotification() {
        return notificationService::sendNotification;
    }
}
