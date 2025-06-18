package com.financialclearing.common.command;

import java.math.BigDecimal;

public record InitiateTransactionCommand(
        String requestId,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        String currency,
        String transactionType
) {}
