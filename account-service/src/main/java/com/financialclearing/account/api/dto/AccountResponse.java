package com.financialclearing.account.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        String accountId,
        String ownerId,
        BigDecimal availableBalance,
        BigDecimal reservedBalance,
        String currency,
        String status,
        Instant createdAt
) {}
