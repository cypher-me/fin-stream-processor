package com.financialclearing.transaction.application.service;

import com.financialclearing.common.command.InitiateTransactionCommand;
import com.financialclearing.common.event.TransactionInitiatedEvent;
import com.financialclearing.common.exception.DuplicateTransactionException;
import com.financialclearing.common.util.EventIdGenerator;
import com.financialclearing.transaction.domain.model.Transaction;
import com.financialclearing.transaction.domain.port.inbound.InitiateTransactionUseCase;
import com.financialclearing.transaction.domain.port.outbound.IdempotencyRepository;
import com.financialclearing.transaction.domain.port.outbound.TransactionEventPublisher;
import com.financialclearing.transaction.domain.port.outbound.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class InitiateTransactionService implements InitiateTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final TransactionEventPublisher transactionEventPublisher;
    private final IdempotencyRepository idempotencyRepository;

    public InitiateTransactionService(TransactionRepository transactionRepository,
                                      TransactionEventPublisher transactionEventPublisher,
                                      IdempotencyRepository idempotencyRepository) {
        this.transactionRepository = transactionRepository;
        this.transactionEventPublisher = transactionEventPublisher;
        this.idempotencyRepository = idempotencyRepository;
    }

    @Override
    public TransactionInitiatedEvent initiateTransaction(InitiateTransactionCommand command) {
        if (idempotencyRepository.hasBeenProcessed(command.requestId())) {
            throw new DuplicateTransactionException(
                    "Transaction request already processed: " + command.requestId());
        }

        Transaction transaction = Transaction.initiate(
                UUID.randomUUID().toString(),
                command.sourceAccountId(),
                command.destinationAccountId(),
                command.amount(),
                command.currency(),
                command.transactionType()
        );

        transactionRepository.save(transaction);
        idempotencyRepository.markAsProcessed(command.requestId());

        TransactionInitiatedEvent event = new TransactionInitiatedEvent(
                EventIdGenerator.generate(),
                transaction.getTransactionId().value(),
                transaction.getSourceAccountId().value(),
                transaction.getDestinationAccountId().value(),
                transaction.getAmount().amount(),
                transaction.getAmount().currency().getCurrencyCode(),
                transaction.getTransactionType().name(),
                Instant.now()
        );

        transactionEventPublisher.publishTransactionInitiated(event);
        return event;
    }
}
