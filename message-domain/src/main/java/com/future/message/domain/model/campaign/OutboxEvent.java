package com.future.message.domain.model.campaign;

import java.time.LocalDateTime;
import java.util.UUID;

public class OutboxEvent {
    private Long id;
    private String eventKey;
    private String topic;
    private String payload;
    private OutboxStatus status;
    private int retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;

    public static OutboxEvent create(String topic, String payload) {
        OutboxEvent event = new OutboxEvent();
        event.eventKey = UUID.randomUUID().toString();
        event.topic = topic;
        event.payload = payload;
        event.status = OutboxStatus.NEW;
        event.retryCount = 0;
        event.nextRetryAt = LocalDateTime.now();
        event.createdAt = LocalDateTime.now();
        return event;
    }

    public void markPublished() {
        this.status = OutboxStatus.PUBLISHED;
        this.publishedAt = LocalDateTime.now();
    }

    public void markFailed() {
        this.status = OutboxStatus.FAILED;
        this.retryCount += 1;
        this.nextRetryAt = LocalDateTime.now().plusSeconds(30L);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEventKey() {
        return eventKey;
    }

    public String getTopic() {
        return topic;
    }

    public String getPayload() {
        return payload;
    }

    public OutboxStatus getStatus() {
        return status;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public LocalDateTime getNextRetryAt() {
        return nextRetryAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void restore(Long id, String eventKey, OutboxStatus status, int retryCount, LocalDateTime nextRetryAt,
                        LocalDateTime createdAt, LocalDateTime publishedAt) {
        this.id = id;
        this.eventKey = eventKey;
        this.status = status;
        this.retryCount = retryCount;
        this.nextRetryAt = nextRetryAt;
        this.createdAt = createdAt;
        this.publishedAt = publishedAt;
    }
}
