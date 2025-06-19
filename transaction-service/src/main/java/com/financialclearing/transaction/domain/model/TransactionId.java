package com.financialclearing.transaction.domain.model;

public record TransactionId(String value) {

    public TransactionId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("TransactionId value must not be blank");
        }
    }
}
