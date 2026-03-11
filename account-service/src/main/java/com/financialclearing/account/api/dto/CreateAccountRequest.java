package com.financialclearing.account.api.dto;

import java.math.BigDecimal;

public record CreateAccountRequest(
        String ownerId,
        BigDecimal initialBalance,
        String currency
) {}
