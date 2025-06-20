package com.financialclearing.transaction.api.controller;

import com.financialclearing.common.command.InitiateTransactionCommand;
import com.financialclearing.common.event.TransactionInitiatedEvent;
import com.financialclearing.transaction.api.dto.InitiateTransactionRequest;
import com.financialclearing.transaction.domain.port.inbound.InitiateTransactionUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final InitiateTransactionUseCase initiateTransactionUseCase;

    public TransactionController(InitiateTransactionUseCase initiateTransactionUseCase) {
        this.initiateTransactionUseCase = initiateTransactionUseCase;
    }

    @PostMapping
    public ResponseEntity<TransactionInitiatedEvent> initiateTransaction(
            @Valid @RequestBody InitiateTransactionRequest request) {
        InitiateTransactionCommand command = new InitiateTransactionCommand(
                request.requestId(),
                request.sourceAccountId(),
                request.destinationAccountId(),
                request.amount(),
                request.currency(),
                request.transactionType()
        );
        TransactionInitiatedEvent event = initiateTransactionUseCase.initiateTransaction(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(event);
    }
}
