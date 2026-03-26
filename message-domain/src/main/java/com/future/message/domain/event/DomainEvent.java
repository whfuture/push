package com.future.message.domain.event;

import java.time.LocalDateTime;

public abstract class DomainEvent {
    private final Long messageId;
    private final String userId;
    private final LocalDateTime timestamp;

    public DomainEvent(Long messageId, String userId) {
        this.messageId = messageId;
        this.userId = userId;
        this.timestamp = LocalDateTime.now();
    }

    public Long getMessageId() {
        return messageId;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
