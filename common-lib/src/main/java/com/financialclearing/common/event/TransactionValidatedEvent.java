package com.financialclearing.common.event;

import java.time.Instant;

public record TransactionValidatedEvent(
        String eventId,
        String transactionId,
        String sagaId,
        Instant occurredAt
) {}
