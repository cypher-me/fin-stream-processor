package com.financialclearing.common.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class KafkaConsumerErrorHandler {

    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerErrorHandler.class);

    private KafkaConsumerErrorHandler() {
    }

    public static void handleDeserializationError(String topic, byte[] payload, Exception ex) {
        logger.error("Deserialization error on topic {} payload length {}: {}",
                topic, payload != null ? payload.length : 0, ex.getMessage());
    }

    public static void handleProcessingError(String topic, String eventId, Exception ex) {
        logger.error("Processing error on topic {} eventId {}: {}",
                topic, eventId, ex.getMessage(), ex);
    }
}
