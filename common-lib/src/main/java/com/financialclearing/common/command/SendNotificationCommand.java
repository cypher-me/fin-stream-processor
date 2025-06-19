package com.financialclearing.common.command;

public record SendNotificationCommand(
        String sagaId,
        String transactionId,
        String notificationType,
        String recipientReference,
        boolean wasSuccessful
) {}
