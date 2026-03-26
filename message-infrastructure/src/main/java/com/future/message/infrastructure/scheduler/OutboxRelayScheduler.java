package com.future.message.infrastructure.scheduler;

import com.future.message.application.service.OutboxRelayApplicationService;
import com.future.message.infrastructure.lock.RedisSimpleLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class OutboxRelayScheduler {
    private static final Logger log = LoggerFactory.getLogger(OutboxRelayScheduler.class);
    private static final String LOCK_KEY = "msg:scheduler:outbox-relay:lock";

    private final OutboxRelayApplicationService outboxRelayApplicationService;
    private final RedisSimpleLock redisSimpleLock;

    @Value("${message.outbox.batch-size:500}")
    private int batchSize;

    @Value("${message.outbox.relay-lock-ttl-ms:5000}")
    private long lockTtlMs;

    public OutboxRelayScheduler(OutboxRelayApplicationService outboxRelayApplicationService,
                                RedisSimpleLock redisSimpleLock) {
        this.outboxRelayApplicationService = outboxRelayApplicationService;
        this.redisSimpleLock = redisSimpleLock;
    }

    @Scheduled(fixedDelayString = "${message.outbox.relay-interval-ms:1000}")
    public void relay() {
        String token = redisSimpleLock.tryLock(LOCK_KEY, lockTtlMs);
        if (token == null) {
            return;
        }
        try {
            int count = outboxRelayApplicationService.relay(batchSize);
            if (count > 0) {
                log.info("Outbox relayed {} events", count);
            }
        } finally {
            redisSimpleLock.unlock(LOCK_KEY, token);
        }
    }
}
