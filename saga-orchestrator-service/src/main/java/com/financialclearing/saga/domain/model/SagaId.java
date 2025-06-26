package com.financialclearing.saga.domain.model;

public record SagaId(String value) {
    public SagaId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("SagaId must not be blank");
        }
    }
}
