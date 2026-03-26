package com.future.message.application.query;

import com.future.message.domain.model.campaign.CampaignStatus;

import java.time.LocalDateTime;

public class CampaignProgressView {
    private final Long campaignId;
    private final String campaignNo;
    private final CampaignStatus status;
    private final long totalTargetCount;
    private final long successCount;
    private final long failureCount;
    private final long pendingCount;
    private final double progressPercent;
    private final LocalDateTime scheduledAt;

    public CampaignProgressView(Long campaignId, String campaignNo, CampaignStatus status, long totalTargetCount,
                                long successCount, long failureCount, long pendingCount, double progressPercent,
                                LocalDateTime scheduledAt) {
        this.campaignId = campaignId;
        this.campaignNo = campaignNo;
        this.status = status;
        this.totalTargetCount = totalTargetCount;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.pendingCount = pendingCount;
        this.progressPercent = progressPercent;
        this.scheduledAt = scheduledAt;
    }

    public Long getCampaignId() {
        return campaignId;
    }

    public String getCampaignNo() {
        return campaignNo;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public long getTotalTargetCount() {
        return totalTargetCount;
    }

    public long getSuccessCount() {
        return successCount;
    }

    public long getFailureCount() {
        return failureCount;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public double getProgressPercent() {
        return progressPercent;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }
}
