package com.financialclearing.common.event;

import java.time.Instant;

public record ClearingCompletedEvent(
        String eventId,
        String sagaId,
        String transactionId,
        String clearingId,
        Instant occurredAt
) {}
