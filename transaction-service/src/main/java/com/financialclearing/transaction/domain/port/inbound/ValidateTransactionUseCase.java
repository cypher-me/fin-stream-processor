package com.financialclearing.transaction.domain.port.inbound;

import com.financialclearing.common.command.ValidateTransactionCommand;

public interface ValidateTransactionUseCase {

    void validateTransaction(ValidateTransactionCommand command);
}
