package com.financialclearing.saga.infrastructure.messaging.consumer;

import com.financialclearing.common.event.*;
import com.financialclearing.saga.application.service.SagaOrchestrationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class SagaEventConsumer {

    private final SagaOrchestrationService orchestrationService;

    public SagaEventConsumer(SagaOrchestrationService orchestrationService) {
        this.orchestrationService = orchestrationService;
    }

    @Bean
    public Consumer<TransactionInitiatedEvent> transactionInitiated() {
        return orchestrationService::onTransactionInitiated;
    }

    @Bean
    public Consumer<TransactionValidatedEvent> transactionValidated() {
        return orchestrationService::onTransactionValidated;
    }

    @Bean
    public Consumer<TransactionValidationFailedEvent> transactionValidationFailed() {
        return orchestrationService::onTransactionValidationFailed;
    }

    @Bean
    public Consumer<AccountFundsReservedEvent> accountFundsReserved() {
        return orchestrationService::onAccountFundsReserved;
    }

    @Bean
    public Consumer<AccountReservationFailedEvent> accountReservationFailed() {
        return orchestrationService::onAccountReservationFailed;
    }

    @Bean
    public Consumer<ClearingCompletedEvent> clearingCompleted() {
        return orchestrationService::onClearingCompleted;
    }

    @Bean
    public Consumer<ClearingFailedEvent> clearingFailed() {
        return orchestrationService::onClearingFailed;
    }

    @Bean
    public Consumer<ReconciliationRecordedEvent> reconciliationRecorded() {
        return orchestrationService::onReconciliationRecorded;
    }

    @Bean
    public Consumer<NotificationSentEvent> notificationSent() {
        return orchestrationService::onNotificationSent;
    }
}
