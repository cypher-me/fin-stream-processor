package com.financialclearing.common.command;

public record ReleaseAccountReservationCommand(
        String sagaId,
        String transactionId,
        String sourceAccountId
) {}
