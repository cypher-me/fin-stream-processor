package com.financialclearing.common.event;

import java.time.Instant;

public record TransactionValidationFailedEvent(
        String eventId,
        String transactionId,
        String failureReason,
        Instant occurredAt
) {}
