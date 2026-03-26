package com.future.message.domain.repository;

import com.future.message.domain.model.campaign.DispatchTask;

import java.util.List;
import java.util.Optional;

public interface DispatchTaskRepository {
    void saveBatch(List<DispatchTask> tasks);

    List<DispatchTask> findPendingTasks(int limit);

    Optional<DispatchTask> findByCampaignAndShard(Long campaignId, int shardNo);

    void update(DispatchTask task);
}
