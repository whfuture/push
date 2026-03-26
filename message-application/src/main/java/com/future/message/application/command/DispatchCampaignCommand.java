package com.future.message.application.command;

public class DispatchCampaignCommand {
    private final Long campaignId;

    public DispatchCampaignCommand(Long campaignId) {
        this.campaignId = campaignId;
    }

    public Long getCampaignId() {
        return campaignId;
    }
}
