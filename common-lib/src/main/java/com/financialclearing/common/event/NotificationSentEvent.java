package com.financialclearing.common.event;

import java.time.Instant;

public record NotificationSentEvent(
        String eventId,
        String sagaId,
        String transactionId,
        String notificationId,
        Instant occurredAt
) {}
