package com.financialclearing.saga.infrastructure.lock;

import com.financialclearing.saga.domain.port.outbound.SagaDistributedLockRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RedisSagaDistributedLockAdapter implements SagaDistributedLockRepository {

    private static final String LOCK_PREFIX = "saga:lock:";

    private final StringRedisTemplate redisTemplate;

    public RedisSagaDistributedLockAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public boolean acquireLock(String sagaId, Duration ttl) {
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(LOCK_PREFIX + sagaId, "locked", ttl);
        return Boolean.TRUE.equals(acquired);
    }

    @Override
    public void releaseLock(String sagaId) {
        redisTemplate.delete(LOCK_PREFIX + sagaId);
    }
}
