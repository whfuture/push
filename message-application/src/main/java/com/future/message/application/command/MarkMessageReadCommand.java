package com.future.message.application.command;

public class MarkMessageReadCommand {
    private final Long messageId;
    private final String userId;

    public MarkMessageReadCommand(Long messageId, String userId) {
        this.messageId = messageId;
        this.userId = userId;
    }

    public Long getMessageId() {
        return messageId;
    }

    public String getUserId() {
        return userId;
    }
}
