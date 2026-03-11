package com.financialclearing.reconciliation.application.service;

import com.financialclearing.common.command.RecordReconciliationCommand;
import com.financialclearing.common.event.ReconciliationRecordedEvent;
import com.financialclearing.common.topic.KafkaTopics;
import com.financialclearing.common.util.EventIdGenerator;
import com.financialclearing.reconciliation.infrastructure.persistence.entity.ReconciliationRecordDocument;
import com.financialclearing.reconciliation.infrastructure.persistence.repository.SpringDataReconciliationRepository;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class ReconciliationService {

    private final SpringDataReconciliationRepository repository;
    private final StreamBridge streamBridge;

    public ReconciliationService(SpringDataReconciliationRepository repository,
                                 StreamBridge streamBridge) {
        this.repository = repository;
        this.streamBridge = streamBridge;
    }

    public void recordReconciliation(RecordReconciliationCommand command) {
        String reconciliationId = UUID.randomUUID().toString();

        ReconciliationRecordDocument doc = new ReconciliationRecordDocument();
        doc.setId(reconciliationId);
        doc.setTransactionId(command.transactionId());
        doc.setSagaId(command.sagaId());
        doc.setClearingId(command.clearingId());
        doc.setExpectedAmount(command.expectedAmount());
        doc.setCurrency(command.currency());
        doc.setStatus("MATCHED");
        doc.setRecordedAt(Instant.now());
        repository.save(doc);

        streamBridge.send(KafkaTopics.Reconciliation.COMPLETED, new ReconciliationRecordedEvent(
                EventIdGenerator.generate(),
                command.sagaId(),
                command.transactionId(),
                reconciliationId,
                "MATCHED",
                Instant.now()
        ));
    }
}
