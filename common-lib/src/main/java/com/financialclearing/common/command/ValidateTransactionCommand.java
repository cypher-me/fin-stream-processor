package com.financialclearing.common.command;

public record ValidateTransactionCommand(
        String sagaId,
        String transactionId
) {}
