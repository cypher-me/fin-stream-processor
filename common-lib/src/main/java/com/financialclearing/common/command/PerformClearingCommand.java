package com.financialclearing.common.command;

import java.math.BigDecimal;

public record PerformClearingCommand(
        String sagaId,
        String transactionId,
        String sourceAccountId,
        String destinationAccountId,
        BigDecimal amount,
        String currency
) {}
