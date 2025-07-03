package com.financialclearing.saga.application.service;

import com.financialclearing.saga.domain.model.SagaInstance;
import com.financialclearing.saga.domain.model.SagaStep;

public class SagaIdempotencyGuard {

    public static boolean stepAlreadyProcessed(SagaInstance saga, SagaStep step) {
        return saga.getStepHistory().stream()
                .anyMatch(log -> log.step() == step);
    }
}
