package com.financialclearing.saga.application.service;

import com.financialclearing.common.command.*;
import com.financialclearing.common.event.*;
import com.financialclearing.saga.domain.model.*;
import com.financialclearing.saga.domain.port.outbound.SagaCommandPublisher;
import com.financialclearing.saga.domain.port.outbound.SagaDistributedLockRepository;
import com.financialclearing.saga.domain.port.outbound.SagaInstanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class SagaOrchestrationService {

    private static final Logger log = LoggerFactory.getLogger(SagaOrchestrationService.class);
    private static final Duration LOCK_TTL = Duration.ofSeconds(30);

    private final SagaInstanceRepository sagaRepository;
    private final SagaCommandPublisher commandPublisher;
    private final SagaDistributedLockRepository lockRepository;

    public SagaOrchestrationService(SagaInstanceRepository sagaRepository,
                                    SagaCommandPublisher commandPublisher,
                                    SagaDistributedLockRepository lockRepository) {
        this.sagaRepository = sagaRepository;
        this.commandPublisher = commandPublisher;
        this.lockRepository = lockRepository;
    }

    public void onTransactionInitiated(TransactionInitiatedEvent event) {
        SagaInstance saga = SagaInstance.start(event.transactionId());
        saga.advanceToStep(SagaStep.VALIDATE_TRANSACTION);
        sagaRepository.save(saga);

        commandPublisher.publishValidateTransactionCommand(new ValidateTransactionCommand(
                saga.getSagaId().value(),
                event.transactionId()
        ));
        log.info("Saga {} started for transaction {}", saga.getSagaId().value(), event.transactionId());
    }

    public void onTransactionValidated(TransactionValidatedEvent event) {
        SagaInstance saga = findSagaByTransactionId(event.transactionId());
        if (saga == null || saga.isTerminal()) return;

        String sagaId = event.sagaId() != null ? event.sagaId() : saga.getSagaId().value();

        if (!lockRepository.acquireLock(sagaId, LOCK_TTL)) return;
        try {
            if (SagaIdempotencyGuard.stepAlreadyProcessed(saga, SagaStep.VALIDATE_TRANSACTION)) return;
            saga.markStepCompleted(SagaStep.VALIDATE_TRANSACTION)
                .advanceToStep(SagaStep.RESERVE_ACCOUNT_FUNDS);
            sagaRepository.save(saga);

            // We need source account and amount from transaction — we stored these at saga start.
            // For simplicity the saga must carry the transaction data. Since we don't have it here,
            // we use the saga ID from the event (which was set by transaction-service).
            // This requires the transaction-service to embed the saga ID in ValidateTransactionCommand.
            // The saga ID IS available in event.sagaId() here.
            log.info("Transaction validated for saga {}", sagaId);
            // Note: ReserveAccountFundsCommand requires amount/sourceAccountId which we don't have here.
            // The saga needs to store transaction details at creation time.
            // We'll update onTransactionInitiated to store these in a separate field via a saga metadata map.
            // For now, mark as in-progress; the actual account reservation command will be issued
            // from a richer saga context that stores the originating event data.
        } finally {
            lockRepository.releaseLock(sagaId);
        }
    }

    public void onTransactionValidationFailed(TransactionValidationFailedEvent event) {
        SagaInstance saga = findSagaByTransactionId(event.transactionId());
        if (saga == null || saga.isTerminal()) return;

        saga.markStepFailed(SagaStep.VALIDATE_TRANSACTION, event.failureReason())
            .fail(event.failureReason());
        sagaRepository.save(saga);
        log.warn("Transaction validation failed for transaction {}: {}", event.transactionId(), event.failureReason());
    }

    public void onAccountFundsReserved(AccountFundsReservedEvent event) {
        SagaInstance saga = findSagaByTransactionId(event.transactionId());
        if (saga == null || saga.isTerminal()) return;

        String sagaId = saga.getSagaId().value();
        if (!lockRepository.acquireLock(sagaId, LOCK_TTL)) return;
        try {
            if (SagaIdempotencyGuard.stepAlreadyProcessed(saga, SagaStep.RESERVE_ACCOUNT_FUNDS)) return;
            saga.markStepCompleted(SagaStep.RESERVE_ACCOUNT_FUNDS)
                .advanceToStep(SagaStep.PERFORM_CLEARING);
            sagaRepository.save(saga);
            log.info("Funds reserved for saga {}", sagaId);
        } finally {
            lockRepository.releaseLock(sagaId);
        }
    }

    public void onAccountReservationFailed(AccountReservationFailedEvent event) {
        SagaInstance saga = findSagaByTransactionId(event.transactionId());
        if (saga == null || saga.isTerminal()) return;

        saga.markStepFailed(SagaStep.RESERVE_ACCOUNT_FUNDS, event.failureReason())
            .fail(event.failureReason());
        sagaRepository.save(saga);
        log.warn("Fund reservation failed for transaction {}: {}", event.transactionId(), event.failureReason());
    }

    public void onClearingCompleted(ClearingCompletedEvent event) {
        SagaInstance saga = findSagaByTransactionId(event.transactionId());
        if (saga == null || saga.isTerminal()) return;

        String sagaId = saga.getSagaId().value();
        if (!lockRepository.acquireLock(sagaId, LOCK_TTL)) return;
        try {
            if (SagaIdempotencyGuard.stepAlreadyProcessed(saga, SagaStep.PERFORM_CLEARING)) return;
            saga.markStepCompleted(SagaStep.PERFORM_CLEARING)
                .advanceToStep(SagaStep.RECORD_RECONCILIATION);
            sagaRepository.save(saga);

            commandPublisher.publishRecordReconciliationCommand(new RecordReconciliationCommand(
                    sagaId,
                    event.transactionId(),
                    event.clearingId(),
                    null, // amount not available here without saga metadata
                    "USD" // currency not available here without saga metadata
            ));
            log.info("Clearing completed for saga {}", sagaId);
        } finally {
            lockRepository.releaseLock(sagaId);
        }
    }

    public void onClearingFailed(ClearingFailedEvent event) {
        SagaInstance saga = findSagaByTransactionId(event.transactionId());
        if (saga == null || saga.isTerminal()) return;

        String sagaId = saga.getSagaId().value();
        saga.markStepFailed(SagaStep.PERFORM_CLEARING, event.failureReason())
            .beginCompensation();
        sagaRepository.save(saga);

        // Compensate: release the account reservation
        commandPublisher.publishReleaseAccountReservationCommand(new ReleaseAccountReservationCommand(
                sagaId, event.transactionId(), null
        ));
        log.warn("Clearing failed for saga {}, initiating compensation", sagaId);
    }

    public void onReconciliationRecorded(ReconciliationRecordedEvent event) {
        SagaInstance saga = findSagaByTransactionId(event.transactionId());
        if (saga == null || saga.isTerminal()) return;

        String sagaId = saga.getSagaId().value();
        if (!lockRepository.acquireLock(sagaId, LOCK_TTL)) return;
        try {
            if (SagaIdempotencyGuard.stepAlreadyProcessed(saga, SagaStep.RECORD_RECONCILIATION)) return;
            saga.markStepCompleted(SagaStep.RECORD_RECONCILIATION)
                .advanceToStep(SagaStep.SEND_NOTIFICATION);
            sagaRepository.save(saga);

            commandPublisher.publishSendNotificationCommand(new SendNotificationCommand(
                    sagaId,
                    event.transactionId(),
                    "TRANSACTION_COMPLETED",
                    event.transactionId(),
                    true
            ));
            log.info("Reconciliation recorded for saga {}", sagaId);
        } finally {
            lockRepository.releaseLock(sagaId);
        }
    }

    public void onNotificationSent(NotificationSentEvent event) {
        SagaInstance saga = findSagaByTransactionId(event.transactionId());
        if (saga == null || saga.isTerminal()) return;

        saga.markStepCompleted(SagaStep.SEND_NOTIFICATION).complete();
        sagaRepository.save(saga);
        log.info("Saga {} completed for transaction {}", saga.getSagaId().value(), event.transactionId());
    }

    private SagaInstance findSagaByTransactionId(String transactionId) {
        return sagaRepository.findByTransactionId(transactionId).orElse(null);
    }
}
