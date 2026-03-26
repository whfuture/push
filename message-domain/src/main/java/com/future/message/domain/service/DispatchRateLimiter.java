package com.future.message.domain.service;

public interface DispatchRateLimiter {
    boolean tryAcquire(String key, int permits, int maxPermits, int seconds);
}
