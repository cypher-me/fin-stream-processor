package com.financialclearing.transaction.domain.port.outbound;

import com.financialclearing.common.event.TransactionInitiatedEvent;
import com.financialclearing.common.event.TransactionValidatedEvent;
import com.financialclearing.common.event.TransactionValidationFailedEvent;

public interface TransactionEventPublisher {

    void publishTransactionInitiated(TransactionInitiatedEvent event);

    void publishTransactionValidated(TransactionValidatedEvent event);

    void publishTransactionValidationFailed(TransactionValidationFailedEvent event);
}
