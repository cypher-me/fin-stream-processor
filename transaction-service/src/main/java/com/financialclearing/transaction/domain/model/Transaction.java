package com.financialclearing.transaction.domain.model;

import java.time.Instant;
import java.util.Currency;

public class Transaction {

    private final TransactionId transactionId;
    private final AccountId sourceAccountId;
    private final AccountId destinationAccountId;
    private final Money amount;
    private final TransactionType transactionType;
    private TransactionStatus status;
    private final Instant submittedAt;
    private Instant lastUpdatedAt;

    private Transaction(TransactionId transactionId,
                        AccountId sourceAccountId,
                        AccountId destinationAccountId,
                        Money amount,
                        TransactionType transactionType,
                        TransactionStatus status,
                        Instant submittedAt,
                        Instant lastUpdatedAt) {
        this.transactionId = transactionId;
        this.sourceAccountId = sourceAccountId;
        this.destinationAccountId = destinationAccountId;
        this.amount = amount;
        this.transactionType = transactionType;
        this.status = status;
        this.submittedAt = submittedAt;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    public static Transaction initiate(String transactionId,
                                       String sourceAccountId,
                                       String destinationAccountId,
                                       java.math.BigDecimal amount,
                                       String currency,
                                       String transactionType) {
        return new Transaction(
                new TransactionId(transactionId),
                new AccountId(sourceAccountId),
                new AccountId(destinationAccountId),
                new Money(amount, Currency.getInstance(currency)),
                TransactionType.valueOf(transactionType),
                new TransactionStatus.Pending(),
                Instant.now(),
                Instant.now()
        );
    }

    public Transaction markAsValidated() {
        this.status = new TransactionStatus.Validated();
        this.lastUpdatedAt = Instant.now();
        return this;
    }

    public Transaction markAsFailed(String failureReason) {
        this.status = new TransactionStatus.Failed(failureReason);
        this.lastUpdatedAt = Instant.now();
        return this;
    }

    public boolean isEligibleForClearing() {
        return status instanceof TransactionStatus.Validated && amount.isPositive();
    }

    public TransactionId getTransactionId() { return transactionId; }
    public AccountId getSourceAccountId() { return sourceAccountId; }
    public AccountId getDestinationAccountId() { return destinationAccountId; }
    public Money getAmount() { return amount; }
    public TransactionType getTransactionType() { return transactionType; }
    public TransactionStatus getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getLastUpdatedAt() { return lastUpdatedAt; }
}
