package com.future.message.domain.service;

public interface DispatchEventPublisher {
    void publish(String topic, String key, String payload);
}
