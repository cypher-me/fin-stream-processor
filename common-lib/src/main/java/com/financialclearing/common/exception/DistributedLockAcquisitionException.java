package com.financialclearing.common.exception;

public class DistributedLockAcquisitionException extends RuntimeException {

    public DistributedLockAcquisitionException(String message) {
        super(message);
    }

    public DistributedLockAcquisitionException(String message, Throwable cause) {
        super(message, cause);
    }
}
