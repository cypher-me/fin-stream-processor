package com.financialclearing.common.event;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountFundsReservedEvent(
        String eventId,
        String sagaId,
        String transactionId,
        String accountId,
        BigDecimal reservedAmount,
        String currency,
        String reservationId,
        Instant occurredAt
) {}
