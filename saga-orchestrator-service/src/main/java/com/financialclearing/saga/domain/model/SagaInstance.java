package com.financialclearing.saga.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SagaInstance {

    private final SagaId sagaId;
    private final String transactionId;
    private SagaStatus status;
    private SagaStep currentStep;
    private final List<SagaStepLog> stepHistory;
    private final Instant startedAt;
    private Instant lastUpdatedAt;
    private int retryCount;
    private String failureReason;

    private SagaInstance(SagaId sagaId, String transactionId) {
        this.sagaId = sagaId;
        this.transactionId = transactionId;
        this.status = SagaStatus.STARTED;
        this.stepHistory = new ArrayList<>();
        this.startedAt = Instant.now();
        this.lastUpdatedAt = Instant.now();
        this.retryCount = 0;
    }

    public static SagaInstance start(String transactionId) {
        return new SagaInstance(new SagaId(UUID.randomUUID().toString()), transactionId);
    }

    public SagaInstance advanceToStep(SagaStep nextStep) {
        this.currentStep = nextStep;
        this.status = SagaStatus.IN_PROGRESS;
        this.lastUpdatedAt = Instant.now();
        return this;
    }

    public SagaInstance markStepCompleted(SagaStep step) {
        stepHistory.add(new SagaStepLog(step, StepOutcome.SUCCESS, Instant.now(), null));
        this.lastUpdatedAt = Instant.now();
        return this;
    }

    public SagaInstance markStepFailed(SagaStep step, String reason) {
        stepHistory.add(new SagaStepLog(step, StepOutcome.FAILED, Instant.now(), reason));
        this.failureReason = reason;
        this.lastUpdatedAt = Instant.now();
        return this;
    }

    public SagaInstance beginCompensation() {
        this.status = SagaStatus.COMPENSATING;
        this.lastUpdatedAt = Instant.now();
        return this;
    }

    public SagaInstance complete() {
        this.status = SagaStatus.COMPLETED;
        this.lastUpdatedAt = Instant.now();
        return this;
    }

    public SagaInstance fail(String reason) {
        this.status = SagaStatus.FAILED;
        this.failureReason = reason;
        this.lastUpdatedAt = Instant.now();
        return this;
    }

    public SagaInstance incrementRetryCount() {
        this.retryCount++;
        this.lastUpdatedAt = Instant.now();
        return this;
    }

    public boolean isCompensating() {
        return status == SagaStatus.COMPENSATING;
    }

    public boolean isTerminal() {
        return status == SagaStatus.COMPLETED || status == SagaStatus.FAILED;
    }

    public SagaId getSagaId() { return sagaId; }
    public String getTransactionId() { return transactionId; }
    public SagaStatus getStatus() { return status; }
    public SagaStep getCurrentStep() { return currentStep; }
    public List<SagaStepLog> getStepHistory() { return List.copyOf(stepHistory); }
    public Instant getStartedAt() { return startedAt; }
    public Instant getLastUpdatedAt() { return lastUpdatedAt; }
    public int getRetryCount() { return retryCount; }
    public String getFailureReason() { return failureReason; }
}
