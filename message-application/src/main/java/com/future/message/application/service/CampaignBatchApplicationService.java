package com.future.message.application.service;

import com.future.message.application.command.CreateCampaignCommand;
import com.future.message.application.command.DispatchCampaignCommand;
import com.future.message.application.command.ReportDispatchResultCommand;
import com.future.message.application.query.CampaignProgressView;
import com.future.message.domain.model.campaign.DispatchTask;
import com.future.message.domain.model.campaign.DispatchTaskPayload;
import com.future.message.domain.model.campaign.OutboxEvent;
import com.future.message.domain.model.campaign.SendCampaign;
import com.future.message.domain.repository.CampaignRepository;
import com.future.message.domain.repository.DispatchTaskRepository;
import com.future.message.domain.repository.OutboxEventRepository;
import com.future.message.domain.service.CampaignProgressCache;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Profile("prod")
public class CampaignBatchApplicationService {
    public static final String DISPATCH_TOPIC = "msg.dispatch.task";

    private final CampaignRepository campaignRepository;
    private final DispatchTaskRepository dispatchTaskRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final CampaignProgressCache campaignProgressCache;

    public CampaignBatchApplicationService(CampaignRepository campaignRepository,
                                           DispatchTaskRepository dispatchTaskRepository,
                                           OutboxEventRepository outboxEventRepository,
                                           CampaignProgressCache campaignProgressCache) {
        this.campaignRepository = campaignRepository;
        this.dispatchTaskRepository = dispatchTaskRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.campaignProgressCache = campaignProgressCache;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createCampaign(CreateCampaignCommand command) {
        SendCampaign campaign = SendCampaign.create(
                command.getCampaignNo(),
                command.getChannelType(),
                command.getTitle(),
                command.getBody(),
                command.getTotalTargetCount(),
                command.getShardSize(),
                command.getScheduledAt()
        );
        return campaignRepository.save(campaign).getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean dispatchCampaign(DispatchCampaignCommand command) {
        boolean claimed = campaignRepository.tryClaimDispatch(command.getCampaignId());
        if (!claimed) {
            return false;
        }

        SendCampaign campaign = campaignRepository.findById(command.getCampaignId())
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found after claim: " + command.getCampaignId()));

        List<DispatchTask> tasks = new ArrayList<DispatchTask>();
        List<OutboxEvent> outboxEvents = new ArrayList<OutboxEvent>();
        long remaining = campaign.getTotalTargetCount();
        long offset = 0L;
        for (int i = 0; i < campaign.getTotalShardCount(); i++) {
            int batchSize = (int) Math.min(campaign.getShardSize(), remaining);
            DispatchTask task = DispatchTask.create(campaign.getId(), i, offset, batchSize);
            tasks.add(task);

            DispatchTaskPayload payload = new DispatchTaskPayload(
                    campaign.getId(),
                    i,
                    offset,
                    batchSize,
                    campaign.getChannelType(),
                    campaign.getTitle(),
                    campaign.getBody()
            );
            outboxEvents.add(OutboxEvent.create(DISPATCH_TOPIC, payload.serialize()));

            offset += batchSize;
            remaining -= batchSize;
        }

        dispatchTaskRepository.saveBatch(tasks);
        outboxEventRepository.saveBatch(outboxEvents);
        campaign.markShardDispatched(tasks.size());
        campaignRepository.update(campaign);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public void reportDispatchResult(ReportDispatchResultCommand command) {
        SendCampaign campaign = campaignRepository.findById(command.getCampaignId())
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found: " + command.getCampaignId()));

        DispatchTask task = dispatchTaskRepository.findByCampaignAndShard(command.getCampaignId(), command.getShardNo())
                .orElseThrow(() -> new IllegalArgumentException("Dispatch task not found: " + command.getCampaignId() + "#" + command.getShardNo()));

        if (command.isTaskSuccess()) {
            task.markCompleted();
        } else {
            task.markFailed(command.getFailureReason());

        }
        dispatchTaskRepository.update(task);

        campaign.recordSendResult(command.getSuccessCount(), command.getFailureCount());
        campaignRepository.update(campaign);

        campaignProgressCache.incrementSuccess(campaign.getId(), command.getSuccessCount());
        campaignProgressCache.incrementFailure(campaign.getId(), command.getFailureCount());
    }

    public CampaignProgressView queryProgress(Long campaignId) {
        SendCampaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new IllegalArgumentException("Campaign not found: " + campaignId));

        long success = Math.max(campaign.getSuccessCount(), campaignProgressCache.getSuccess(campaignId));
        long failure = Math.max(campaign.getFailureCount(), campaignProgressCache.getFailure(campaignId));
        long pending = Math.max(0L, campaign.getTotalTargetCount() - success - failure);
        double progress = campaign.getTotalTargetCount() == 0L ? 0D
                : ((success + failure) * 100.0D / campaign.getTotalTargetCount());

        return new CampaignProgressView(
                campaign.getId(),
                campaign.getCampaignNo(),
                campaign.getStatus(),
                campaign.getTotalTargetCount(),
                success,
                failure,
                pending,
                progress,
                campaign.getScheduledAt()
        );
    }

}
