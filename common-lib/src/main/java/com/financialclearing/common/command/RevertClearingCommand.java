package com.financialclearing.common.command;

public record RevertClearingCommand(
        String sagaId,
        String transactionId
) {}
