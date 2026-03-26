package com.future.message.infrastructure.scheduler;

import com.future.message.application.command.DispatchCampaignCommand;
import com.future.message.application.service.CampaignBatchApplicationService;
import com.future.message.domain.model.campaign.SendCampaign;
import com.future.message.domain.repository.CampaignRepository;
import com.future.message.infrastructure.lock.RedisSimpleLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Profile("prod")
public class ScheduledCampaignDispatcher {
    private static final Logger log = LoggerFactory.getLogger(ScheduledCampaignDispatcher.class);
    private static final String LOCK_KEY = "msg:scheduler:campaign-dispatch:lock";

    private final RedisSimpleLock redisSimpleLock;
    private final CampaignRepository campaignRepository;
    private final CampaignBatchApplicationService campaignBatchApplicationService;

    @Value("${message.scheduler.dispatch-scan-limit:200}")
    private int scanLimit;

    @Value("${message.scheduler.dispatch-lock-ttl-ms:5000}")
    private long lockTtlMs;

    public ScheduledCampaignDispatcher(RedisSimpleLock redisSimpleLock,
                                       CampaignRepository campaignRepository,
                                       CampaignBatchApplicationService campaignBatchApplicationService) {
        this.redisSimpleLock = redisSimpleLock;
        this.campaignRepository = campaignRepository;
        this.campaignBatchApplicationService = campaignBatchApplicationService;
    }

    @Scheduled(fixedDelayString = "${message.scheduler.dispatch-interval-ms:1000}")
    public void dispatchDueCampaigns() {
        String token = redisSimpleLock.tryLock(LOCK_KEY, lockTtlMs);
        if (token == null) {
            return;
        }
        try {
            List<SendCampaign> dueCampaigns = campaignRepository.findDueScheduledCampaigns(LocalDateTime.now(), scanLimit);
            int triggered = 0;
            for (SendCampaign due : dueCampaigns) {
                boolean dispatched = campaignBatchApplicationService.dispatchCampaign(new DispatchCampaignCommand(due.getId()));
                if (dispatched) {
                    triggered += 1;
                }
            }
            if (triggered > 0) {
                log.info("Triggered {} scheduled campaigns", triggered);
            }
        } finally {
            redisSimpleLock.unlock(LOCK_KEY, token);
        }
    }
}
