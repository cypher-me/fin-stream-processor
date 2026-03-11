package com.financialclearing.saga.infrastructure.messaging.publisher;

import com.financialclearing.common.command.*;
import com.financialclearing.common.topic.KafkaTopics;
import com.financialclearing.saga.domain.port.outbound.SagaCommandPublisher;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
public class KafkaSagaCommandPublisher implements SagaCommandPublisher {

    private final StreamBridge streamBridge;

    public KafkaSagaCommandPublisher(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @Override
    public void publishValidateTransactionCommand(ValidateTransactionCommand command) {
        streamBridge.send(KafkaTopics.Transaction.VALIDATE_COMMAND, command);
    }

    @Override
    public void publishReserveAccountFundsCommand(ReserveAccountFundsCommand command) {
        streamBridge.send(KafkaTopics.Account.RESERVE_COMMAND, command);
    }

    @Override
    public void publishPerformClearingCommand(PerformClearingCommand command) {
        streamBridge.send(KafkaTopics.Clearing.PERFORM_COMMAND, command);
    }

    @Override
    public void publishRecordReconciliationCommand(RecordReconciliationCommand command) {
        streamBridge.send(KafkaTopics.Reconciliation.RECORD_COMMAND, command);
    }

    @Override
    public void publishReleaseAccountReservationCommand(ReleaseAccountReservationCommand command) {
        streamBridge.send(KafkaTopics.Account.RELEASE_RESERVATION_COMMAND, command);
    }

    @Override
    public void publishSendNotificationCommand(SendNotificationCommand command) {
        streamBridge.send(KafkaTopics.Notification.SEND_COMMAND, command);
    }
}
