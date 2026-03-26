package com.future.message.domain.event;

public class MessageSendFailedEvent extends DomainEvent {
    private final String reason;
    private final int retryCount;
    private final String channel;

    public MessageSendFailedEvent(Long messageId, String userId, String channel, String reason, int retryCount) {
        super(messageId, userId);
        this.channel = channel;
        this.reason = reason;
        this.retryCount = retryCount;
    }

    public String getReason() {
        return reason;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public String getChannel() {
        return channel;
    }
}
