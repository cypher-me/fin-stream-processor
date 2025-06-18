package com.financialclearing.common.util;

import java.util.UUID;

public final class EventIdGenerator {

    private EventIdGenerator() {
    }

    public static String generate() {
        return UUID.randomUUID().toString();
    }
}
