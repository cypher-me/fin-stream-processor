package com.financialclearing.common.event;

import java.time.Instant;

public record ClearingFailedEvent(
        String eventId,
        String sagaId,
        String transactionId,
        String failureReason,
        Instant occurredAt
) {}
