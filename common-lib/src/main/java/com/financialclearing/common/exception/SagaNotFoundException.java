package com.financialclearing.common.exception;

public class SagaNotFoundException extends RuntimeException {

    public SagaNotFoundException(String message) {
        super(message);
    }

    public SagaNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
