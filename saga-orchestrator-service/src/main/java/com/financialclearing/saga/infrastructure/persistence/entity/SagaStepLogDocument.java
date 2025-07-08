package com.financialclearing.saga.infrastructure.persistence.entity;

import java.time.Instant;

public class SagaStepLogDocument {

    private String step;
    private String outcome;
    private Instant executedAt;
    private String details;

    public String getStep() { return step; }
    public void setStep(String step) { this.step = step; }
    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }
    public Instant getExecutedAt() { return executedAt; }
    public void setExecutedAt(Instant executedAt) { this.executedAt = executedAt; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
