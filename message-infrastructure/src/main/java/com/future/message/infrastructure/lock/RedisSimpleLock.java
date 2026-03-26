package com.future.message.infrastructure.lock;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@Profile("prod")
public class RedisSimpleLock {
    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<Long> unlockScript;

    public RedisSimpleLock(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.unlockScript = new DefaultRedisScript<Long>();
        this.unlockScript.setResultType(Long.class);
        this.unlockScript.setScriptText(
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                        "return redis.call('del', KEYS[1]) " +
                        "else return 0 end"
        );
    }

    public String tryLock(String key, long ttlMillis) {
        String token = UUID.randomUUID().toString();
        Boolean ok = redisTemplate.opsForValue().setIfAbsent(key, token, ttlMillis, TimeUnit.MILLISECONDS);
        if (ok == null || !ok.booleanValue()) {
            return null;
        }
        return token;
    }

    public void unlock(String key, String token) {
        if (token == null) {
            return;
        }
        redisTemplate.execute(unlockScript, Arrays.asList(key), token);
    }
}
