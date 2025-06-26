package com.financialclearing.saga.domain.model;

import java.time.Instant;

public record SagaStepLog(
        SagaStep step,
        StepOutcome outcome,
        Instant executedAt,
        String details
) {}
