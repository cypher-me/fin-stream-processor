package com.financialclearing.transaction.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionTest {

    @Test
    void initiatesTransactionWithPendingStatus() {
        Transaction transaction = buildTransaction();
        assertThat(transaction.getStatus()).isInstanceOf(TransactionStatus.Pending.class);
    }

    @Test
    void marksTransactionAsValidated() {
        Transaction transaction = buildTransaction().markAsValidated();
        assertThat(transaction.getStatus()).isInstanceOf(TransactionStatus.Validated.class);
    }

    @Test
    void marksTransactionAsFailedWithReason() {
        Transaction transaction = buildTransaction().markAsFailed("Insufficient funds");
        assertThat(transaction.getStatus()).isInstanceOf(TransactionStatus.Failed.class);
        assertThat(((TransactionStatus.Failed) transaction.getStatus()).reason())
                .isEqualTo("Insufficient funds");
    }

    @Test
    void isEligibleForClearingAfterValidation() {
        Transaction transaction = buildTransaction().markAsValidated();
        assertThat(transaction.isEligibleForClearing()).isTrue();
    }

    @Test
    void isNotEligibleForClearingWhenPending() {
        assertThat(buildTransaction().isEligibleForClearing()).isFalse();
    }

    private Transaction buildTransaction() {
        return Transaction.initiate(
                "txn-001", "acc-source", "acc-dest",
                new BigDecimal("250.00"), "USD", "CREDIT_TRANSFER");
    }
}
