package com.financialclearing.transaction.domain.model;

public sealed interface TransactionStatus permits
        TransactionStatus.Pending,
        TransactionStatus.Validated,
        TransactionStatus.Clearing,
        TransactionStatus.Cleared,
        TransactionStatus.Failed,
        TransactionStatus.Compensated {

    record Pending() implements TransactionStatus {}
    record Validated() implements TransactionStatus {}
    record Clearing() implements TransactionStatus {}
    record Cleared() implements TransactionStatus {}
    record Failed(String reason) implements TransactionStatus {}
    record Compensated() implements TransactionStatus {}
}
