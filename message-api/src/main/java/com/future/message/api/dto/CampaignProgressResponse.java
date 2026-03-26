package com.future.message.api.dto;

import com.future.message.domain.model.campaign.CampaignStatus;

import java.time.LocalDateTime;

public class CampaignProgressResponse {
    private Long campaignId;
    private String campaignNo;
    private CampaignStatus status;
    private long totalTargetCount;
    private long successCount;
    private long failureCount;
    private long pendingCount;
    private double progressPercent;
    private LocalDateTime scheduledAt;

    public Long getCampaignId() {
        return campaignId;
    }

    public void setCampaignId(Long campaignId) {
        this.campaignId = campaignId;
    }

    public String getCampaignNo() {
        return campaignNo;
    }

    public void setCampaignNo(String campaignNo) {
        this.campaignNo = campaignNo;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public void setStatus(CampaignStatus status) {
        this.status = status;
    }

    public long getTotalTargetCount() {
        return totalTargetCount;
    }

    public void setTotalTargetCount(long totalTargetCount) {
        this.totalTargetCount = totalTargetCount;
    }

    public long getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(long successCount) {
        this.successCount = successCount;
    }

    public long getFailureCount() {
        return failureCount;
    }

    public void setFailureCount(long failureCount) {
        this.failureCount = failureCount;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(long pendingCount) {
        this.pendingCount = pendingCount;
    }

    public double getProgressPercent() {
        return progressPercent;
    }

    public void setProgressPercent(double progressPercent) {
        this.progressPercent = progressPercent;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
}
