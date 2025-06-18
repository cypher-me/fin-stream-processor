package com.financialclearing.common.exception;

public class SagaStateConflictException extends RuntimeException {

    public SagaStateConflictException(String message) {
        super(message);
    }

    public SagaStateConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
