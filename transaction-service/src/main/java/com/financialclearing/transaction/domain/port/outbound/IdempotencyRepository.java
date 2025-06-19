package com.financialclearing.transaction.domain.port.outbound;

public interface IdempotencyRepository {

    boolean hasBeenProcessed(String requestId);

    void markAsProcessed(String requestId);
}
