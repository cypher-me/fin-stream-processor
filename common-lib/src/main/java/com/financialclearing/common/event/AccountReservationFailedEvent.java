package com.financialclearing.common.event;

import java.time.Instant;

public record AccountReservationFailedEvent(
        String eventId,
        String sagaId,
        String transactionId,
        String accountId,
        String failureReason,
        Instant occurredAt
) {}
