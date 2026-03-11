package com.financialclearing.account.infrastructure.messaging.publisher;

import com.financialclearing.account.domain.port.outbound.AccountEventPublisher;
import com.financialclearing.common.event.AccountFundsReservedEvent;
import com.financialclearing.common.event.AccountReservationFailedEvent;
import com.financialclearing.common.event.AccountReservationReleasedEvent;
import com.financialclearing.common.topic.KafkaTopics;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
public class KafkaAccountEventPublisher implements AccountEventPublisher {

    private final StreamBridge streamBridge;

    public KafkaAccountEventPublisher(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    @Override
    public void publishFundsReserved(AccountFundsReservedEvent event) {
        streamBridge.send(KafkaTopics.Account.FUNDS_RESERVED, event);
    }

    @Override
    public void publishReservationFailed(AccountReservationFailedEvent event) {
        streamBridge.send(KafkaTopics.Account.RESERVATION_FAILED, event);
    }

    @Override
    public void publishReservationReleased(AccountReservationReleasedEvent event) {
        streamBridge.send(KafkaTopics.Account.RESERVATION_RELEASED, event);
    }
}
