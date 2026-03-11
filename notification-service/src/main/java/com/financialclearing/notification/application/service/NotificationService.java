package com.financialclearing.notification.application.service;

import com.financialclearing.common.command.SendNotificationCommand;
import com.financialclearing.common.event.NotificationSentEvent;
import com.financialclearing.common.topic.KafkaTopics;
import com.financialclearing.common.util.EventIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final StreamBridge streamBridge;

    public NotificationService(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void sendNotification(SendNotificationCommand command) {
        // Simulate sending notification (log it)
        log.info("Sending notification type={} for transaction={} wasSuccessful={}",
                command.notificationType(), command.transactionId(), command.wasSuccessful());

        String notificationId = UUID.randomUUID().toString();
        streamBridge.send(KafkaTopics.Notification.SENT, new NotificationSentEvent(
                EventIdGenerator.generate(),
                command.sagaId(),
                command.transactionId(),
                notificationId,
                Instant.now()
        ));
    }
}
