package com.financialclearing.transaction.infrastructure.cache;

import com.financialclearing.transaction.domain.port.outbound.IdempotencyRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RedisIdempotencyAdapter implements IdempotencyRepository {

    private static final String KEY_PREFIX = "idempotency:transaction-service:";
    private static final Duration TTL = Duration.ofHours(24);

    private final StringRedisTemplate stringRedisTemplate;

    public RedisIdempotencyAdapter(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean hasBeenProcessed(String requestId) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(KEY_PREFIX + requestId));
    }

    @Override
    public void markAsProcessed(String requestId) {
        stringRedisTemplate.opsForValue().set(KEY_PREFIX + requestId, "1", TTL);
    }
}
