package com.future.message.api.controller;

import com.future.message.api.dto.ApiResponse;
import com.future.message.api.dto.CampaignProgressResponse;
import com.future.message.api.dto.CreateCampaignRequest;
import com.future.message.application.command.CreateCampaignCommand;
import com.future.message.application.command.DispatchCampaignCommand;
import com.future.message.application.query.CampaignProgressView;
import com.future.message.application.service.CampaignBatchApplicationService;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.time.LocalDateTime;

@RestController
@Profile("prod")
@RequestMapping("/api/v1/campaigns")
public class CampaignController {
    private final CampaignBatchApplicationService campaignBatchApplicationService;

    public CampaignController(CampaignBatchApplicationService campaignBatchApplicationService) {
        this.campaignBatchApplicationService = campaignBatchApplicationService;
    }

    @PostMapping
    public ApiResponse<Long> createCampaign(@Valid @RequestBody CreateCampaignRequest request) {
        String campaignNo = request.getCampaignNo();
        if (campaignNo == null || campaignNo.trim().isEmpty()) {
            campaignNo = "cmp-" + System.currentTimeMillis();
        }

        Long campaignId = campaignBatchApplicationService.createCampaign(
                new CreateCampaignCommand(
                        campaignNo,
                        request.getChannelType(),
                        request.getTitle(),
                        request.getBody(),
                        request.getTotalTargetCount(),
                        request.getShardSize(),
                        request.getScheduledAt()
                )
        );
        boolean shouldDispatchNow = request.isAutoDispatch()
                && (request.getScheduledAt() == null || !request.getScheduledAt().isAfter(LocalDateTime.now()));
        if (shouldDispatchNow) {
            campaignBatchApplicationService.dispatchCampaign(new DispatchCampaignCommand(campaignId));
        }
        return ApiResponse.success(campaignId);
    }

    @PostMapping("/{campaignId}/dispatch")
    public ApiResponse<Void> dispatch(@PathVariable("campaignId") Long campaignId) {
        boolean dispatched = campaignBatchApplicationService.dispatchCampaign(new DispatchCampaignCommand(campaignId));
        if (!dispatched) {
            throw new IllegalStateException("Campaign cannot be dispatched now or already dispatched: " + campaignId);
        }
        return ApiResponse.success(null);
    }

    @GetMapping("/{campaignId}/progress")
    public ApiResponse<CampaignProgressResponse> progress(@PathVariable("campaignId") Long campaignId) {
        CampaignProgressView view = campaignBatchApplicationService.queryProgress(campaignId);
        CampaignProgressResponse response = new CampaignProgressResponse();
        response.setCampaignId(view.getCampaignId());
        response.setCampaignNo(view.getCampaignNo());
        response.setStatus(view.getStatus());
        response.setTotalTargetCount(view.getTotalTargetCount());
        response.setSuccessCount(view.getSuccessCount());
        response.setFailureCount(view.getFailureCount());
        response.setPendingCount(view.getPendingCount());
        response.setProgressPercent(view.getProgressPercent());
        response.setScheduledAt(view.getScheduledAt());
        return ApiResponse.success(response);
    }
}
