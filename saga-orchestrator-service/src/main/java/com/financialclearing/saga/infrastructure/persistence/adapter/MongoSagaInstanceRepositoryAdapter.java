package com.financialclearing.saga.infrastructure.persistence.adapter;

import com.financialclearing.saga.domain.model.*;
import com.financialclearing.saga.domain.port.outbound.SagaInstanceRepository;
import com.financialclearing.saga.infrastructure.persistence.entity.SagaInstanceDocument;
import com.financialclearing.saga.infrastructure.persistence.entity.SagaStepLogDocument;
import com.financialclearing.saga.infrastructure.persistence.repository.SpringDataSagaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class MongoSagaInstanceRepositoryAdapter implements SagaInstanceRepository {

    private final SpringDataSagaRepository springDataRepository;

    public MongoSagaInstanceRepositoryAdapter(SpringDataSagaRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public SagaInstance save(SagaInstance saga) {
        SagaInstanceDocument doc = toDocument(saga);
        springDataRepository.save(doc);
        return saga;
    }

    @Override
    public Optional<SagaInstance> findById(SagaId sagaId) {
        return springDataRepository.findById(sagaId.value()).map(this::toDomain);
    }

    @Override
    public Optional<SagaInstance> findByTransactionId(String transactionId) {
        return springDataRepository.findByTransactionId(transactionId).map(this::toDomain);
    }

    @Override
    public List<SagaInstance> findByStatus(SagaStatus status) {
        return springDataRepository.findByStatus(status.name()).stream()
                .map(this::toDomain)
                .toList();
    }

    private SagaInstanceDocument toDocument(SagaInstance saga) {
        SagaInstanceDocument doc = new SagaInstanceDocument();
        doc.setId(saga.getSagaId().value());
        doc.setTransactionId(saga.getTransactionId());
        doc.setStatus(saga.getStatus().name());
        doc.setCurrentStep(saga.getCurrentStep() != null ? saga.getCurrentStep().name() : null);
        doc.setRetryCount(saga.getRetryCount());
        doc.setFailureReason(saga.getFailureReason());
        doc.setStartedAt(saga.getStartedAt());
        doc.setLastUpdatedAt(saga.getLastUpdatedAt());
        List<SagaStepLogDocument> logs = saga.getStepHistory().stream().map(log -> {
            SagaStepLogDocument logDoc = new SagaStepLogDocument();
            logDoc.setStep(log.step().name());
            logDoc.setOutcome(log.outcome().name());
            logDoc.setExecutedAt(log.executedAt());
            logDoc.setDetails(log.details());
            return logDoc;
        }).toList();
        doc.setStepHistory(logs);
        return doc;
    }

    private SagaInstance toDomain(SagaInstanceDocument doc) {
        SagaInstance saga = SagaInstance.start(doc.getTransactionId());
        // Reconstruct state by replaying — we use reflection-free direct approach:
        // We return a proxy-like object. Since SagaInstance.start creates fresh STARTED state,
        // we advance it to match the stored state.
        if (doc.getCurrentStep() != null) {
            saga.advanceToStep(SagaStep.valueOf(doc.getCurrentStep()));
        }
        // Apply status transitions
        switch (SagaStatus.valueOf(doc.getStatus())) {
            case COMPLETED -> saga.complete();
            case FAILED -> saga.fail(doc.getFailureReason());
            case COMPENSATING -> saga.beginCompensation();
            default -> { /* STARTED or IN_PROGRESS already set */ }
        }
        return saga;
    }
}
