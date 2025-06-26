package com.financialclearing.saga.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SagaInstanceTest {

    @Test
    void startsWithStartedStatus() {
        SagaInstance saga = SagaInstance.start("txn-001");
        assertThat(saga.getStatus()).isEqualTo(SagaStatus.STARTED);
        assertThat(saga.getSagaId()).isNotNull();
        assertThat(saga.getTransactionId()).isEqualTo("txn-001");
    }

    @Test
    void advancesToNextStepAndSetsInProgressStatus() {
        SagaInstance saga = SagaInstance.start("txn-001");
        saga.advanceToStep(SagaStep.VALIDATE_TRANSACTION);
        assertThat(saga.getStatus()).isEqualTo(SagaStatus.IN_PROGRESS);
        assertThat(saga.getCurrentStep()).isEqualTo(SagaStep.VALIDATE_TRANSACTION);
    }

    @Test
    void marksStepCompletedAndLogsToHistory() {
        SagaInstance saga = SagaInstance.start("txn-001");
        saga.advanceToStep(SagaStep.VALIDATE_TRANSACTION);
        saga.markStepCompleted(SagaStep.VALIDATE_TRANSACTION);
        assertThat(saga.getStepHistory()).hasSize(1);
        assertThat(saga.getStepHistory().get(0).outcome()).isEqualTo(StepOutcome.SUCCESS);
    }

    @Test
    void transitionsToCompensatingStatusOnBeginCompensation() {
        SagaInstance saga = SagaInstance.start("txn-001");
        saga.beginCompensation();
        assertThat(saga.isCompensating()).isTrue();
    }

    @Test
    void completionAndFailureAreTerminalStates() {
        assertThat(SagaInstance.start("txn-001").complete().isTerminal()).isTrue();
        assertThat(SagaInstance.start("txn-001").fail("error").isTerminal()).isTrue();
        assertThat(SagaInstance.start("txn-001").isTerminal()).isFalse();
    }

    @Test
    void tracksRetryCount() {
        SagaInstance saga = SagaInstance.start("txn-001");
        saga.incrementRetryCount().incrementRetryCount();
        assertThat(saga.getRetryCount()).isEqualTo(2);
    }
}
