package com.financialclearing.transaction.domain.port.inbound;

import com.financialclearing.common.command.InitiateTransactionCommand;
import com.financialclearing.common.event.TransactionInitiatedEvent;

public interface InitiateTransactionUseCase {

    TransactionInitiatedEvent initiateTransaction(InitiateTransactionCommand command);
}
