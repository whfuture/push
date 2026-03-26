package com.future.message.domain.event;

public class MessageRevokedEvent extends DomainEvent {
    public MessageRevokedEvent(Long messageId, String userId) {
        super(messageId, userId);
    }
}
