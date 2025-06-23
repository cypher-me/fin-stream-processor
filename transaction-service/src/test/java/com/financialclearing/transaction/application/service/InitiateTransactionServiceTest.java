package com.financialclearing.transaction.application.service;

import com.financialclearing.common.command.InitiateTransactionCommand;
import com.financialclearing.common.exception.DuplicateTransactionException;
import com.financialclearing.transaction.domain.model.Transaction;
import com.financialclearing.transaction.domain.port.outbound.IdempotencyRepository;
import com.financialclearing.transaction.domain.port.outbound.TransactionEventPublisher;
import com.financialclearing.transaction.domain.port.outbound.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InitiateTransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionEventPublisher transactionEventPublisher;

    @Mock
    private IdempotencyRepository idempotencyRepository;

    @InjectMocks
    private InitiateTransactionService initiateTransactionService;

    @Test
    void initiatesTransactionAndPublishesEventOnHappyPath() {
        when(idempotencyRepository.hasBeenProcessed("req-001")).thenReturn(false);
        when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = initiateTransactionService.initiateTransaction(buildCommand("req-001"));

        assertThat(result.transactionId()).isNotBlank();
        verify(transactionEventPublisher).publishTransactionInitiated(any());
        verify(idempotencyRepository).markAsProcessed("req-001");
    }

    @Test
    void throwsDuplicateTransactionExceptionWhenRequestAlreadyProcessed() {
        when(idempotencyRepository.hasBeenProcessed("req-dup")).thenReturn(true);

        assertThatThrownBy(() -> initiateTransactionService.initiateTransaction(buildCommand("req-dup")))
                .isInstanceOf(DuplicateTransactionException.class);

        verify(transactionRepository, never()).save(any());
        verify(transactionEventPublisher, never()).publishTransactionInitiated(any());
    }

    private InitiateTransactionCommand buildCommand(String requestId) {
        return new InitiateTransactionCommand(
                requestId, "acc-001", "acc-002",
                new BigDecimal("100.00"), "USD", "CREDIT_TRANSFER");
    }
}
