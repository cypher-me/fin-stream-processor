package com.financialclearing.common.exception;

public class ClearingRecordNotFoundException extends RuntimeException {

    public ClearingRecordNotFoundException(String message) {
        super(message);
    }

    public ClearingRecordNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
