package com.future.message.domain.event;

import com.future.message.domain.model.message.ChannelType;

public class MessageCreatedEvent extends DomainEvent {
    private final ChannelType channelType;

    public MessageCreatedEvent(Long messageId, String userId, ChannelType channelType) {
        super(messageId, userId);
        this.channelType = channelType;
    }

    public ChannelType getChannelType() {
        return channelType;
    }
}
