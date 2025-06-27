package com.financialclearing.saga.domain.port.outbound;

import java.time.Duration;

public interface SagaDistributedLockRepository {

    boolean acquireLock(String sagaId, Duration ttl);

    void releaseLock(String sagaId);
}
