package com.future.message.domain.model.campaign;

import java.time.LocalDateTime;

public class DispatchTask {
    private Long id;
    private Long campaignId;
    private int shardNo;
    private long startOffset;
    private int batchSize;
    private DispatchTaskStatus status;
    private int retryCount;
    private String lastError;
    private LocalDateTime nextRetryAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DispatchTask create(Long campaignId, int shardNo, long startOffset, int batchSize) {
        DispatchTask task = new DispatchTask();
        task.campaignId = campaignId;
        task.shardNo = shardNo;
        task.startOffset = startOffset;
        task.batchSize = batchSize;
        task.status = DispatchTaskStatus.PENDING;
        task.retryCount = 0;
        task.createdAt = LocalDateTime.now();
        task.updatedAt = LocalDateTime.now();
        return task;
    }

    public void markPublished() {
        this.status = DispatchTaskStatus.PUBLISHED;
        this.updatedAt = LocalDateTime.now();
    }

    public void markConsuming() {
        this.status = DispatchTaskStatus.CONSUMING;
        this.updatedAt = LocalDateTime.now();
    }

    public void markCompleted() {
        this.status = DispatchTaskStatus.COMPLETED;
        this.updatedAt = LocalDateTime.now();
    }

    public void markFailed(String error) {
        this.status = DispatchTaskStatus.FAILED;
        this.lastError = error;
        this.retryCount += 1;
        this.nextRetryAt = LocalDateTime.now().plusMinutes(1L);
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCampaignId() {
        return campaignId;
    }

    public int getShardNo() {
        return shardNo;
    }

    public long getStartOffset() {
        return startOffset;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public DispatchTaskStatus getStatus() {
        return status;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public String getLastError() {
        return lastError;
    }

    public LocalDateTime getNextRetryAt() {
        return nextRetryAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void restore(Long id, DispatchTaskStatus status, int retryCount, String lastError,
                        LocalDateTime nextRetryAt, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.status = status;
        this.retryCount = retryCount;
        this.lastError = lastError;
        this.nextRetryAt = nextRetryAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
