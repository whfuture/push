package com.future.message.infrastructure.kafka;

import com.future.message.domain.service.DispatchEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Profile("prod")
public class KafkaDispatchEventPublisher implements DispatchEventPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaDispatchEventPublisher(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(String topic, String key, String payload) {
        try {
            kafkaTemplate.send(topic, key, payload).get(5, TimeUnit.SECONDS);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to publish kafka event, topic=" + topic + ", key=" + key, ex);
        }
    }
}
