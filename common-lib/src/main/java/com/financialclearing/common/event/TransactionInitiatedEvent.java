package com.financialclearing.common.event;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionInitiatedEvent(
        String eventId,
        String transactionId,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        String currency,
        String transactionType,
        Instant occurredAt
) {}
