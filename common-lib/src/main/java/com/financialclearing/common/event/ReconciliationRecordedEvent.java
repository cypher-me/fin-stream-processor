package com.financialclearing.common.event;

import java.time.Instant;

public record ReconciliationRecordedEvent(
        String eventId,
        String sagaId,
        String transactionId,
        String reconciliationId,
        String status,
        Instant occurredAt
) {}
