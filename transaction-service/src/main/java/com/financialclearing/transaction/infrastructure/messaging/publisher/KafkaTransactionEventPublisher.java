package com.financialclearing.transaction.infrastructure.messaging.publisher;

import com.financialclearing.common.event.TransactionInitiatedEvent;
import com.financialclearing.common.event.TransactionValidatedEvent;
import com.financialclearing.common.event.TransactionValidationFailedEvent;
import com.financialclearing.common.topic.KafkaTopics;
import com.financialclearing.transaction.domain.port.outbound.TransactionEventPublisher;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
public class KafkaTransactionEventPublisher implements TransactionEventPublisher {

    private final StreamBridge streamBridge;

    public KafkaTransactionEventPublisher(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @Override
    public void publishTransactionInitiated(TransactionInitiatedEvent event) {
        streamBridge.send(KafkaTopics.Transaction.INITIATED, event);
    }

    @Override
    public void publishTransactionValidated(TransactionValidatedEvent event) {
        streamBridge.send(KafkaTopics.Transaction.VALIDATED, event);
    }

    @Override
    public void publishTransactionValidationFailed(TransactionValidationFailedEvent event) {
        streamBridge.send(KafkaTopics.Transaction.VALIDATION_FAILED, event);
    }
}
