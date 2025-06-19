package com.financialclearing.transaction.domain.model;

public record AccountId(String value) {

    public AccountId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("AccountId value must not be blank");
        }
    }
}
