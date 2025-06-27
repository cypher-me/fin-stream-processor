package com.financialclearing.saga.domain.port.outbound;

import com.financialclearing.saga.domain.model.SagaId;
import com.financialclearing.saga.domain.model.SagaInstance;
import com.financialclearing.saga.domain.model.SagaStatus;

import java.util.List;
import java.util.Optional;

public interface SagaInstanceRepository {

    SagaInstance save(SagaInstance sagaInstance);

    Optional<SagaInstance> findById(SagaId sagaId);

    Optional<SagaInstance> findByTransactionId(String transactionId);

    List<SagaInstance> findByStatus(SagaStatus status);
}
