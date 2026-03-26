package com.future.message.domain.repository;

import com.future.message.domain.model.campaign.SendCampaign;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CampaignRepository {
    SendCampaign save(SendCampaign campaign);

    Optional<SendCampaign> findById(Long id);

    void update(SendCampaign campaign);

    List<SendCampaign> findDueScheduledCampaigns(LocalDateTime now, int limit);

    boolean tryClaimDispatch(Long campaignId);
}
