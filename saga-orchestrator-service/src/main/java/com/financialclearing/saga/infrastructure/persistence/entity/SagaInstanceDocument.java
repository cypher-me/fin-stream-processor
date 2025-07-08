package com.financialclearing.saga.infrastructure.persistence.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "saga_instances")
@CompoundIndex(name = "status_last_updated", def = "{'status': 1, 'lastUpdatedAt': 1}")
public class SagaInstanceDocument {

    @Id
    private String id;

    @Indexed
    private String transactionId;

    @Indexed
    private String status;

    private String currentStep;
    private int retryCount;
    private String failureReason;
    private Instant startedAt;
    private Instant lastUpdatedAt;
    private List<SagaStepLogDocument> stepHistory;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCurrentStep() { return currentStep; }
    public void setCurrentStep(String currentStep) { this.currentStep = currentStep; }
    public int getRetryCount() { return retryCount; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getLastUpdatedAt() { return lastUpdatedAt; }
    public void setLastUpdatedAt(Instant lastUpdatedAt) { this.lastUpdatedAt = lastUpdatedAt; }
    public List<SagaStepLogDocument> getStepHistory() { return stepHistory; }
    public void setStepHistory(List<SagaStepLogDocument> stepHistory) { this.stepHistory = stepHistory; }
}
