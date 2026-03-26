package com.future.message.domain.model.campaign;

import com.future.message.domain.model.message.ChannelType;

import java.time.LocalDateTime;

public class SendCampaign {
    private Long id;
    private String campaignNo;
    private ChannelType channelType;
    private String title;
    private String body;
    private long totalTargetCount;
    private int shardSize;
    private int totalShardCount;
    private int dispatchedShardCount;
    private long successCount;
    private long failureCount;
    private CampaignStatus status;
    private LocalDateTime scheduledAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SendCampaign create(String campaignNo, ChannelType channelType, String title, String body,
                                      long totalTargetCount, int shardSize, LocalDateTime scheduledAt) {
        if (campaignNo == null || campaignNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Campaign no cannot be empty");
        }
        if (channelType == null) {
            throw new IllegalArgumentException("Channel type cannot be null");
        }
        if (totalTargetCount <= 0L) {
            throw new IllegalArgumentException("Total target count must be positive");
        }
        if (shardSize <= 0) {
            throw new IllegalArgumentException("Shard size must be positive");
        }
        SendCampaign campaign = new SendCampaign();
        campaign.campaignNo = campaignNo;
        campaign.channelType = channelType;
        campaign.title = title;
        campaign.body = body;
        campaign.totalTargetCount = totalTargetCount;
        campaign.shardSize = shardSize;
        campaign.totalShardCount = (int) ((totalTargetCount + shardSize - 1) / shardSize);
        campaign.dispatchedShardCount = 0;
        campaign.successCount = 0L;
        campaign.failureCount = 0L;
        campaign.scheduledAt = scheduledAt;
        campaign.status = isFutureSchedule(scheduledAt) ? CampaignStatus.SCHEDULED : CampaignStatus.CREATED;
        campaign.createdAt = LocalDateTime.now();
        campaign.updatedAt = LocalDateTime.now();
        return campaign;
    }

    private static boolean isFutureSchedule(LocalDateTime scheduledAt) {
        return scheduledAt != null && scheduledAt.isAfter(LocalDateTime.now());
    }

    public void markDispatching() {
        if (status == CampaignStatus.CANCELED) {
            throw new IllegalStateException("Canceled campaign cannot be dispatched");
        }
        this.status = CampaignStatus.DISPATCHING;
        this.updatedAt = LocalDateTime.now();
    }

    public void markShardDispatched(int shardCount) {
        this.dispatchedShardCount += shardCount;
        this.updatedAt = LocalDateTime.now();
    }

    public void recordSendResult(long success, long failure) {
        if (success < 0 || failure < 0) {
            throw new IllegalArgumentException("Result count cannot be negative");
        }
        this.successCount += success;
        this.failureCount += failure;
        this.updatedAt = LocalDateTime.now();
        if (this.successCount + this.failureCount >= this.totalTargetCount) {
            this.status = CampaignStatus.COMPLETED;
        }
    }

    public void markFailed() {
        this.status = CampaignStatus.FAILED;
        this.updatedAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = CampaignStatus.CANCELED;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCampaignNo() {
        return campaignNo;
    }

    public ChannelType getChannelType() {
        return channelType;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public long getTotalTargetCount() {
        return totalTargetCount;
    }

    public int getShardSize() {
        return shardSize;
    }

    public int getTotalShardCount() {
        return totalShardCount;
    }

    public int getDispatchedShardCount() {
        return dispatchedShardCount;
    }

    public long getSuccessCount() {
        return successCount;
    }

    public long getFailureCount() {
        return failureCount;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void restore(Long id, int dispatchedShardCount, long successCount, long failureCount,
                        CampaignStatus status, LocalDateTime scheduledAt,
                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.dispatchedShardCount = dispatchedShardCount;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.status = status;
        this.scheduledAt = scheduledAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}
