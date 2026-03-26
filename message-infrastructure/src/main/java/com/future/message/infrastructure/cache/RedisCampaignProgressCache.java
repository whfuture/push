package com.future.message.infrastructure.cache;

import com.future.message.domain.service.CampaignProgressCache;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Profile("prod")
public class RedisCampaignProgressCache implements CampaignProgressCache {
    private static final long TTL_SECONDS = 86400L * 3L;
    private final StringRedisTemplate redisTemplate;

    public RedisCampaignProgressCache(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void incrementSuccess(Long campaignId, long delta) {
        String key = successKey(campaignId);
        redisTemplate.opsForValue().increment(key, delta);
        redisTemplate.expire(key, TTL_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public void incrementFailure(Long campaignId, long delta) {
        String key = failureKey(campaignId);
        redisTemplate.opsForValue().increment(key, delta);
        redisTemplate.expire(key, TTL_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public long getSuccess(Long campaignId) {
        String value = redisTemplate.opsForValue().get(successKey(campaignId));
        return value == null ? 0L : Long.parseLong(value);
    }

    @Override
    public long getFailure(Long campaignId) {
        String value = redisTemplate.opsForValue().get(failureKey(campaignId));
        return value == null ? 0L : Long.parseLong(value);
    }

    private String successKey(Long campaignId) {
        return "msg:campaign:progress:" + campaignId + ":success";
    }

    private String failureKey(Long campaignId) {
        return "msg:campaign:progress:" + campaignId + ":failure";
    }
}
