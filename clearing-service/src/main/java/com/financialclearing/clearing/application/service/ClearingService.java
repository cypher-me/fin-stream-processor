package com.financialclearing.clearing.application.service;

import com.financialclearing.clearing.domain.model.ClearingMethod;
import com.financialclearing.clearing.domain.model.ClearingRecord;
import com.financialclearing.clearing.infrastructure.messaging.publisher.KafkaClearingEventPublisher;
import com.financialclearing.clearing.infrastructure.persistence.entity.ClearingRecordDocument;
import com.financialclearing.clearing.infrastructure.persistence.repository.SpringDataClearingRepository;
import com.financialclearing.common.command.PerformClearingCommand;
import com.financialclearing.common.command.RevertClearingCommand;
import com.financialclearing.common.event.ClearingCompletedEvent;
import com.financialclearing.common.event.ClearingFailedEvent;
import com.financialclearing.common.event.ClearingRevertedEvent;
import com.financialclearing.common.util.EventIdGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class ClearingService {

    private final SpringDataClearingRepository clearingRepository;
    private final KafkaClearingEventPublisher eventPublisher;
    private final ClearingMethodResolver methodResolver;

    @Value("${clearing.simulation.delay-ms:200}")
    private long simulationDelayMs;

    public ClearingService(SpringDataClearingRepository clearingRepository,
                           KafkaClearingEventPublisher eventPublisher,
                           ClearingMethodResolver methodResolver) {
        this.clearingRepository = clearingRepository;
        this.eventPublisher = eventPublisher;
        this.methodResolver = methodResolver;
    }

    public void performClearing(PerformClearingCommand command) {
        ClearingMethod method = methodResolver.resolve(
                command.sourceAccountId(), command.destinationAccountId());

        String clearingId = UUID.randomUUID().toString();
        ClearingRecord record = new ClearingRecord(
                clearingId,
                command.transactionId(),
                command.sagaId(),
                command.sourceAccountId(),
                command.destinationAccountId(),
                command.amount(),
                command.currency(),
                method
        );

        try {
            // Simulate clearing process
            if (simulationDelayMs > 0) {
                Thread.sleep(simulationDelayMs);
            }
            record.markAsSettled();
            saveRecord(record);

            eventPublisher.publishClearingCompleted(new ClearingCompletedEvent(
                    EventIdGenerator.generate(),
                    command.sagaId(),
                    command.transactionId(),
                    clearingId,
                    Instant.now()
            ));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            record.markAsFailed("Clearing interrupted");
            saveRecord(record);
            publishFailed(command, e.getMessage());
        } catch (Exception e) {
            record.markAsFailed(e.getMessage());
            saveRecord(record);
            publishFailed(command, e.getMessage());
        }
    }

    public void revertClearing(RevertClearingCommand command) {
        clearingRepository.findByTransactionId(command.transactionId()).ifPresent(doc -> {
            doc.setStatus("REVERTED");
            clearingRepository.save(doc);
            eventPublisher.publishClearingReverted(new ClearingRevertedEvent(
                    EventIdGenerator.generate(),
                    command.sagaId(),
                    command.transactionId(),
                    doc.getId(),
                    Instant.now()
            ));
        });
    }

    private void saveRecord(ClearingRecord record) {
        ClearingRecordDocument doc = new ClearingRecordDocument();
        doc.setId(record.getClearingId());
        doc.setTransactionId(record.getTransactionId());
        doc.setSagaId(record.getSagaId());
        doc.setSourceAccountId(record.getSourceAccountId());
        doc.setDestinationAccountId(record.getDestinationAccountId());
        doc.setAmount(record.getAmount());
        doc.setCurrency(record.getCurrency());
        doc.setMethod(record.getMethod().name());
        doc.setStatus(record.getStatus().name());
        doc.setInitiatedAt(record.getInitiatedAt());
        doc.setSettledAt(record.getSettledAt());
        doc.setFailureReason(record.getFailureReason());
        clearingRepository.save(doc);
    }

    private void publishFailed(PerformClearingCommand command, String reason) {
        eventPublisher.publishClearingFailed(new ClearingFailedEvent(
                EventIdGenerator.generate(),
                command.sagaId(),
                command.transactionId(),
                reason,
                Instant.now()
        ));
    }
}
