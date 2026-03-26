package com.future.message.domain.event;

public class MessageSentEvent extends DomainEvent {
    private final String providerMessageId;
    private final String channel;

    public MessageSentEvent(Long messageId, String userId, String channel, String providerMessageId) {
        super(messageId, userId);
        this.channel = channel;
        this.providerMessageId = providerMessageId;
    }

    public String getProviderMessageId() {
        return providerMessageId;
    }

    public String getChannel() {
        return channel;
    }
}
