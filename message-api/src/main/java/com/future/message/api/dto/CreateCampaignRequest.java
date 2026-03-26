package com.future.message.api.dto;

import com.future.message.domain.model.message.ChannelType;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class CreateCampaignRequest {
    private String campaignNo;
    @NotNull
    private ChannelType channelType;
    private String title;
    @NotBlank
    private String body;
    @Min(1)
    private long totalTargetCount;
    @Min(1)
    private int shardSize = 10000;
    private boolean autoDispatch = true;
    private LocalDateTime scheduledAt;

    public String getCampaignNo() {
        return campaignNo;
    }

    public void setCampaignNo(String campaignNo) {
        this.campaignNo = campaignNo;
    }

    public ChannelType getChannelType() {
        return channelType;
    }

    public void setChannelType(ChannelType channelType) {
        this.channelType = channelType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public long getTotalTargetCount() {
        return totalTargetCount;
    }

    public void setTotalTargetCount(long totalTargetCount) {
        this.totalTargetCount = totalTargetCount;
    }

    public int getShardSize() {
        return shardSize;
    }

    public void setShardSize(int shardSize) {
        this.shardSize = shardSize;
    }

    public boolean isAutoDispatch() {
        return autoDispatch;
    }

    public void setAutoDispatch(boolean autoDispatch) {
        this.autoDispatch = autoDispatch;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
}
