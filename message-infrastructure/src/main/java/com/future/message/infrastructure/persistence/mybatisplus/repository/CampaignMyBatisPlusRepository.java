package com.future.message.infrastructure.persistence.mybatisplus.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.future.message.domain.model.campaign.CampaignStatus;
import com.future.message.domain.model.campaign.SendCampaign;
import com.future.message.domain.model.message.ChannelType;
import com.future.message.domain.repository.CampaignRepository;
import com.future.message.infrastructure.persistence.mybatisplus.entity.CampaignEntity;
import com.future.message.infrastructure.persistence.mybatisplus.mapper.CampaignMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("prod")
public class CampaignMyBatisPlusRepository implements CampaignRepository {
    private final CampaignMapper campaignMapper;

    public CampaignMyBatisPlusRepository(CampaignMapper campaignMapper) {
        this.campaignMapper = campaignMapper;
    }

    @Override
    public SendCampaign save(SendCampaign campaign) {
        CampaignEntity entity = toEntity(campaign);
        campaignMapper.insert(entity);
        campaign.setId(entity.getId());
        return campaign;
    }

    @Override
    public Optional<SendCampaign> findById(Long id) {
        CampaignEntity entity = campaignMapper.selectById(id);
        if (entity == null) {
            return Optional.empty();
        }
        return Optional.of(toDomain(entity));
    }

    @Override
    public void update(SendCampaign campaign) {
        campaignMapper.updateById(toEntity(campaign));
    }

    @Override
    public List<SendCampaign> findDueScheduledCampaigns(LocalDateTime now, int limit) {
        LambdaQueryWrapper<CampaignEntity> wrapper = new LambdaQueryWrapper<CampaignEntity>()
                .eq(CampaignEntity::getStatus, CampaignStatus.SCHEDULED.name())
                .le(CampaignEntity::getScheduledAt, now)
                .orderByAsc(CampaignEntity::getScheduledAt)
                .last("LIMIT " + limit);
        List<CampaignEntity> rows = campaignMapper.selectList(wrapper);
        List<SendCampaign> result = new ArrayList<SendCampaign>();
        for (CampaignEntity row : rows) {
            result.add(toDomain(row));
        }
        return result;
    }

    @Override
    public boolean tryClaimDispatch(Long campaignId) {
        CampaignEntity updateEntity = new CampaignEntity();
        updateEntity.setStatus(CampaignStatus.DISPATCHING.name());
        updateEntity.setUpdatedAt(LocalDateTime.now());
        LambdaUpdateWrapper<CampaignEntity> wrapper = new LambdaUpdateWrapper<CampaignEntity>()
                .eq(CampaignEntity::getId, campaignId)
                .eq(CampaignEntity::getDispatchedShardCount, 0)
                .in(CampaignEntity::getStatus, Arrays.asList(CampaignStatus.CREATED.name(), CampaignStatus.SCHEDULED.name()));
        return campaignMapper.update(updateEntity, wrapper) > 0;
    }

    private CampaignEntity toEntity(SendCampaign campaign) {
        CampaignEntity entity = new CampaignEntity();
        entity.setId(campaign.getId());
        entity.setCampaignNo(campaign.getCampaignNo());
        entity.setChannelType(campaign.getChannelType().name());
        entity.setTitle(campaign.getTitle());
        entity.setBody(campaign.getBody());
        entity.setTotalTargetCount(campaign.getTotalTargetCount());
        entity.setShardSize(campaign.getShardSize());
        entity.setTotalShardCount(campaign.getTotalShardCount());
        entity.setDispatchedShardCount(campaign.getDispatchedShardCount());
        entity.setSuccessCount(campaign.getSuccessCount());
        entity.setFailureCount(campaign.getFailureCount());
        entity.setStatus(campaign.getStatus().name());
        entity.setScheduledAt(campaign.getScheduledAt());
        entity.setCreatedAt(campaign.getCreatedAt());
        entity.setUpdatedAt(campaign.getUpdatedAt());
        return entity;
    }

    private SendCampaign toDomain(CampaignEntity entity) {
        SendCampaign campaign = SendCampaign.create(
                entity.getCampaignNo(),
                ChannelType.valueOf(entity.getChannelType()),
                entity.getTitle(),
                entity.getBody(),
                entity.getTotalTargetCount(),
                entity.getShardSize(),
                entity.getScheduledAt()
        );
        campaign.restore(
                entity.getId(),
                entity.getDispatchedShardCount(),
                entity.getSuccessCount(),
                entity.getFailureCount(),
                CampaignStatus.valueOf(entity.getStatus()),
                entity.getScheduledAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
        return campaign;
    }
}
