package com.future.message.domain.service;

public class MessageSenderResult {
    private final boolean success;
    private final String providerMessageId;
    private final String failureReason;

    private MessageSenderResult(boolean success, String providerMessageId, String failureReason) {
        this.success = success;
        this.providerMessageId = providerMessageId;
        this.failureReason = failureReason;
    }

    public static MessageSenderResult success(String providerMessageId) {
        return new MessageSenderResult(true, providerMessageId, null);
    }

    public static MessageSenderResult failure(String failureReason) {
        return new MessageSenderResult(false, null, failureReason);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getProviderMessageId() {
        return providerMessageId;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
