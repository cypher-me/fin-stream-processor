package com.financialclearing.common.command;

import java.math.BigDecimal;

public record ReserveAccountFundsCommand(
        String sagaId,
        String transactionId,
        String sourceAccountId,
        BigDecimal amount,
        String currency
) {}
