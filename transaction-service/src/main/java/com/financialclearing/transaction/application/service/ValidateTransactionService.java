package com.financialclearing.transaction.application.service;

import com.financialclearing.common.command.ValidateTransactionCommand;
import com.financialclearing.common.event.TransactionValidatedEvent;
import com.financialclearing.common.event.TransactionValidationFailedEvent;
import com.financialclearing.common.exception.TransactionNotFoundException;
import com.financialclearing.common.util.EventIdGenerator;
import com.financialclearing.transaction.domain.model.Transaction;
import com.financialclearing.transaction.domain.model.TransactionId;
import com.financialclearing.transaction.domain.port.inbound.ValidateTransactionUseCase;
import com.financialclearing.transaction.domain.port.outbound.TransactionEventPublisher;
import com.financialclearing.transaction.domain.port.outbound.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
public class ValidateTransactionService implements ValidateTransactionUseCase {

    private static final Set<String> SUPPORTED_CURRENCIES = Set.of("USD", "EUR", "GBP", "JPY", "CHF");

    private final TransactionRepository transactionRepository;
    private final TransactionEventPublisher transactionEventPublisher;

    public ValidateTransactionService(TransactionRepository transactionRepository,
                                      TransactionEventPublisher transactionEventPublisher) {
        this.transactionRepository = transactionRepository;
        this.transactionEventPublisher = transactionEventPublisher;
    }

    @Override
    public void validateTransaction(ValidateTransactionCommand command) {
        Transaction transaction = transactionRepository.findById(new TransactionId(command.transactionId()))
                .orElseThrow(() -> new TransactionNotFoundException(
                        "Transaction not found: " + command.transactionId()));

        String validationFailureReason = findValidationFailureReason(transaction);

        if (validationFailureReason != null) {
            transactionRepository.save(transaction.markAsFailed(validationFailureReason));
            transactionEventPublisher.publishTransactionValidationFailed(
                    new TransactionValidationFailedEvent(
                            EventIdGenerator.generate(),
                            command.transactionId(),
                            validationFailureReason,
                            Instant.now()
                    )
            );
            return;
        }

        transactionRepository.save(transaction.markAsValidated());
        transactionEventPublisher.publishTransactionValidated(
                new TransactionValidatedEvent(
                        EventIdGenerator.generate(),
                        command.transactionId(),
                        command.sagaId(),
                        Instant.now()
                )
        );
    }

    private String findValidationFailureReason(Transaction transaction) {
        if (!transaction.getAmount().isPositive()) {
            return "Transaction amount must be positive";
        }
        if (transaction.getSourceAccountId().equals(transaction.getDestinationAccountId())) {
            return "Source and destination accounts must differ";
        }
        String currencyCode = transaction.getAmount().currency().getCurrencyCode();
        if (!SUPPORTED_CURRENCIES.contains(currencyCode)) {
            return "Unsupported currency: " + currencyCode;
        }
        return null; 
    }
}
