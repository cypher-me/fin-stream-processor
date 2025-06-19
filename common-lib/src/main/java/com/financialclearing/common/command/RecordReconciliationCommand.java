package com.financialclearing.common.command;

import java.math.BigDecimal;

public record RecordReconciliationCommand(
        String sagaId,
        String transactionId,
        String clearingId,
        BigDecimal expectedAmount,
        String currency
) {}
