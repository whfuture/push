package com.future.message.domain.event;

public class MessageExpiredEvent extends DomainEvent {
    public MessageExpiredEvent(Long messageId, String userId) {
        super(messageId, userId);
    }
}
