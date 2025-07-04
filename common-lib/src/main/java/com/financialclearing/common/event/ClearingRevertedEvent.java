package com.financialclearing.common.event;

import java.time.Instant;

public record ClearingRevertedEvent(
        String eventId,
        String sagaId,
        String transactionId,
        String clearingId,
        Instant occurredAt
) {}
