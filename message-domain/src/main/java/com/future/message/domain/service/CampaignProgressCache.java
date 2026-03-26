package com.future.message.domain.service;

public interface CampaignProgressCache {
    void incrementSuccess(Long campaignId, long delta);

    void incrementFailure(Long campaignId, long delta);

    long getSuccess(Long campaignId);

    long getFailure(Long campaignId);
}
