package com.future.message.domain.event;

public class MessageReadEvent extends DomainEvent {
    public MessageReadEvent(Long messageId, String userId) {
        super(messageId, userId);
    }
}
