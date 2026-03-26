package com.future.message.infrastructure.ratelimit;

import com.future.message.domain.service.DispatchRateLimiter;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@Profile("prod")
public class RedisDispatchRateLimiter implements DispatchRateLimiter {
    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<Long> script;

    public RedisDispatchRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.script = new DefaultRedisScript<Long>();
        this.script.setResultType(Long.class);
        this.script.setScriptText(
                "local current = redis.call('get', KEYS[1]) " +
                        "local permits = tonumber(ARGV[1]) " +
                        "local ttl = tonumber(ARGV[2]) " +
                        "local maxPermits = tonumber(ARGV[3]) " +
                        "if not current then " +
                        "  if permits > maxPermits then return 0 end " +
                        "  redis.call('set', KEYS[1], permits, 'EX', ttl) " +
                        "  return 1 " +
                        "end " +
                        "current = tonumber(current) " +
                        "if current + permits > maxPermits then return 0 end " +
                        "redis.call('incrby', KEYS[1], permits) " +
                        "return 1"
        );
    }

    @Override
    public boolean tryAcquire(String key, int permits, int maxPermits, int seconds) {
        Long result = redisTemplate.execute(
                script,
                Collections.singletonList(key),
                String.valueOf(permits),
                String.valueOf(seconds),
                String.valueOf(maxPermits)
        );
        return result != null && result.longValue() == 1L;
    }
}
