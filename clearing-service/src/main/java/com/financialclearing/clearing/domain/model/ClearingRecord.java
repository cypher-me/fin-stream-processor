package com.financialclearing.clearing.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

public class ClearingRecord {

    private final String clearingId;
    private final String transactionId;
    private final String sagaId;
    private final String sourceAccountId;
    private final String destinationAccountId;
    private final BigDecimal amount;
    private final String currency;
    private final ClearingMethod method;
    private ClearingStatus status;
    private final Instant initiatedAt;
    private Instant settledAt;
    private String failureReason;

    public ClearingRecord(String clearingId, String transactionId, String sagaId,
                          String sourceAccountId, String destinationAccountId,
                          BigDecimal amount, String currency, ClearingMethod method) {
        this.clearingId = clearingId;
        this.transactionId = transactionId;
        this.sagaId = sagaId;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.amount = amount;
        this.currency = currency;
        this.method = method;
        this.status = ClearingStatus.PENDING;
        this.initiatedAt = Instant.now();
    }

    public ClearingRecord markAsSettled() {
        this.status = ClearingStatus.SETTLED;
        this.settledAt = Instant.now();
        return this;
    }

    public ClearingRecord markAsFailed(String reason) {
        this.status = ClearingStatus.FAILED;
        this.failureReason = reason;
        return this;
    }

    public ClearingRecord revert() {
        this.status = ClearingStatus.REVERTED;
        return this;
    }

    public String getClearingId() { return clearingId; }
    public String getTransactionId() { return transactionId; }
    public String getSagaId() { return sagaId; }
    public String getSourceAccountId() { return sourceAccountId; }
    public String getDestinationAccountId() { return destinationAccountId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public ClearingMethod getMethod() { return method; }
    public ClearingStatus getStatus() { return status; }
    public Instant getInitiatedAt() { return initiatedAt; }
    public Instant getSettledAt() { return settledAt; }
    public String getFailureReason() { return failureReason; }
}
