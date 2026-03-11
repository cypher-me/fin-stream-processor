package com.financialclearing.clearing.infrastructure.messaging.publisher;

import com.financialclearing.common.event.ClearingCompletedEvent;
import com.financialclearing.common.event.ClearingFailedEvent;
import com.financialclearing.common.event.ClearingRevertedEvent;
import com.financialclearing.common.topic.KafkaTopics;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;

@Component
public class KafkaClearingEventPublisher {

    private final StreamBridge streamBridge;

    public KafkaClearingEventPublisher(StreamBridge streamBridge) {
        this.streamBridge = streamBridge;
    }

    public void publishClearingCompleted(ClearingCompletedEvent event) {
        streamBridge.send(KafkaTopics.Clearing.COMPLETED, event);
    }

    public void publishClearingFailed(ClearingFailedEvent event) {
        streamBridge.send(KafkaTopics.Clearing.FAILED, event);
    }

    public void publishClearingReverted(ClearingRevertedEvent event) {
        streamBridge.send(KafkaTopics.Clearing.REVERTED, event);
    }
}
