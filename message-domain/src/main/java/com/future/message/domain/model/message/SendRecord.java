package com.future.message.domain.model.message;

import java.time.LocalDateTime;

public class SendRecord {
    private final SendStatus status;
    private final String providerMessageId;
    private final String failureReason;
    private final LocalDateTime sentAt;
    private final int retryCount;

    private SendRecord(SendStatus status, String providerMessageId, String failureReason, LocalDateTime sentAt, int retryCount) {
        this.status = status;
        this.providerMessageId = providerMessageId;
        this.failureReason = failureReason;
        this.sentAt = sentAt;
        this.retryCount = retryCount;
    }

    public static SendRecord initial() {
        return new SendRecord(SendStatus.PENDING, null, null, null, 0);
    }

    public SendRecord recordSuccess(String providerMessageId) {
        return new SendRecord(SendStatus.SENT, providerMessageId, null, LocalDateTime.now(), retryCount);
    }

    public SendRecord recordFailure(String failureReason) {
        return new SendRecord(SendStatus.FAILED, null, failureReason, null, retryCount + 1);
    }

    public SendStatus getStatus() {
        return status;
    }

    public String getProviderMessageId() {
        return providerMessageId;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public int getRetryCount() {
        return retryCount;
    }
}
