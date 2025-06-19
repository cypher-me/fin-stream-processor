package com.financialclearing.common.event;

import java.time.Instant;

public record AccountReservationReleasedEvent(
        String eventId,
        String sagaId,
        String transactionId,
        String reservationId,
        Instant occurredAt
) {}
