package com.future.message.infrastructure.kafka;

import com.future.message.application.command.ReportDispatchResultCommand;
import com.future.message.application.service.CampaignBatchApplicationService;
import com.future.message.domain.model.campaign.DispatchTaskPayload;
import com.future.message.domain.model.message.ChannelType;
import com.future.message.domain.service.DispatchRateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class KafkaDispatchTaskConsumer {
    private static final Logger log = LoggerFactory.getLogger(KafkaDispatchTaskConsumer.class);

    private final CampaignBatchApplicationService campaignBatchApplicationService;
    private final DispatchRateLimiter dispatchRateLimiter;

    @Value("${message.dispatch.max-qps:10000}")
    private int maxQps;

    public KafkaDispatchTaskConsumer(CampaignBatchApplicationService campaignBatchApplicationService,
                                     DispatchRateLimiter dispatchRateLimiter) {
        this.campaignBatchApplicationService = campaignBatchApplicationService;
        this.dispatchRateLimiter = dispatchRateLimiter;
    }

    @KafkaListener(
            topics = "${message.kafka.dispatch-topic:msg.dispatch.task}",
            groupId = "${message.kafka.dispatch-group:msg-dispatch-worker}",
            concurrency = "${message.kafka.dispatch-concurrency:8}"
    )
    public void consume(String payloadText, Acknowledgment acknowledgment) {
        DispatchTaskPayload payload = DispatchTaskPayload.deserialize(payloadText);
        String limiterKey = "msg:rl:global:" + (System.currentTimeMillis() / 1000L);
        boolean acquired = dispatchRateLimiter.tryAcquire(limiterKey, payload.getBatchSize(), maxQps, 1);
        if (!acquired) {
            throw new IllegalStateException("Rate limit reached for dispatch");
        }

        try {
            long failure = estimateFailure(payload);
            long success = payload.getBatchSize() - failure;

            campaignBatchApplicationService.reportDispatchResult(
                    new ReportDispatchResultCommand(
                            payload.getCampaignId(),
                            payload.getShardNo(),
                            success,
                            failure,
                            true,
                            null
                    )
            );
            acknowledgment.acknowledge();
        } catch (Exception ex) {
            log.error("Dispatch task consume failed, campaignId={}, shardNo={}",
                    payload.getCampaignId(),
                    payload.getShardNo(),
                    ex);
            campaignBatchApplicationService.reportDispatchResult(
                    new ReportDispatchResultCommand(
                            payload.getCampaignId(),
                            payload.getShardNo(),
                            0L,
                            0L,
                            false,
                            ex.getMessage()
                    )
            );
            throw ex;
        }
    }

    private long estimateFailure(DispatchTaskPayload payload) {
        if (payload.getChannelType() == ChannelType.IN_APP) {
            return 0L;
        }
        long fail = payload.getBatchSize() / 100L;
        return Math.max(1L, fail);
    }
}
