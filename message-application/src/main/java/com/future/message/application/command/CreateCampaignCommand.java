package com.future.message.application.command;

import com.future.message.domain.model.message.ChannelType;

import java.time.LocalDateTime;

public class CreateCampaignCommand {
    private final String campaignNo;
    private final ChannelType channelType;
    private final String title;
    private final String body;
    private final long totalTargetCount;
    private final int shardSize;
    private final LocalDateTime scheduledAt;

    public CreateCampaignCommand(String campaignNo, ChannelType channelType, String title, String body,
                                 long totalTargetCount, int shardSize, LocalDateTime scheduledAt) {
        this.campaignNo = campaignNo;
        this.channelType = channelType;
        this.title = title;
        this.body = body;
        this.totalTargetCount = totalTargetCount;
        this.shardSize = shardSize;
        this.scheduledAt = scheduledAt;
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

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }
}
