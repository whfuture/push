package com.future.message.infrastructure.persistence.mybatisplus.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.future.message.domain.model.campaign.DispatchTask;
import com.future.message.domain.model.campaign.DispatchTaskStatus;
import com.future.message.domain.repository.DispatchTaskRepository;
import com.future.message.infrastructure.persistence.mybatisplus.entity.DispatchTaskEntity;
import com.future.message.infrastructure.persistence.mybatisplus.mapper.DispatchTaskMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("prod")
public class DispatchTaskMyBatisPlusRepository implements DispatchTaskRepository {
    private final DispatchTaskMapper dispatchTaskMapper;

    public DispatchTaskMyBatisPlusRepository(DispatchTaskMapper dispatchTaskMapper) {
        this.dispatchTaskMapper = dispatchTaskMapper;
    }

    @Override
    public void saveBatch(List<DispatchTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return;
        }
        for (DispatchTask task : tasks) {
            dispatchTaskMapper.insert(toEntity(task));
        }
    }

    @Override
    public List<DispatchTask> findPendingTasks(int limit) {
        LambdaQueryWrapper<DispatchTaskEntity> wrapper = new LambdaQueryWrapper<DispatchTaskEntity>()
                .in(DispatchTaskEntity::getStatus, Arrays.asList(DispatchTaskStatus.PENDING.name(), DispatchTaskStatus.FAILED.name()))
                .le(DispatchTaskEntity::getNextRetryAt, LocalDateTime.now())
                .orderByAsc(DispatchTaskEntity::getId)
                .last("LIMIT " + limit);
        List<DispatchTaskEntity> rows = dispatchTaskMapper.selectList(wrapper);
        List<DispatchTask> result = new ArrayList<DispatchTask>();
        for (DispatchTaskEntity entity : rows) {
            result.add(toDomain(entity));
        }
        return result;
    }

    @Override
    public Optional<DispatchTask> findByCampaignAndShard(Long campaignId, int shardNo) {
        LambdaQueryWrapper<DispatchTaskEntity> wrapper = new LambdaQueryWrapper<DispatchTaskEntity>()
                .eq(DispatchTaskEntity::getCampaignId, campaignId)
                .eq(DispatchTaskEntity::getShardNo, shardNo)
                .last("LIMIT 1");
        DispatchTaskEntity entity = dispatchTaskMapper.selectOne(wrapper);
        if (entity == null) {
            return Optional.empty();
        }
        return Optional.of(toDomain(entity));
    }

    @Override
    public void update(DispatchTask task) {
        dispatchTaskMapper.updateById(toEntity(task));
    }

    private DispatchTaskEntity toEntity(DispatchTask task) {
        DispatchTaskEntity entity = new DispatchTaskEntity();
        entity.setId(task.getId());
        entity.setCampaignId(task.getCampaignId());
        entity.setShardNo(task.getShardNo());
        entity.setStartOffset(task.getStartOffset());
        entity.setBatchSize(task.getBatchSize());
        entity.setStatus(task.getStatus().name());
        entity.setRetryCount(task.getRetryCount());
        entity.setLastError(task.getLastError());
        entity.setNextRetryAt(task.getNextRetryAt());
        entity.setCreatedAt(task.getCreatedAt());
        entity.setUpdatedAt(task.getUpdatedAt());
        return entity;
    }

    private DispatchTask toDomain(DispatchTaskEntity entity) {
        DispatchTask task = DispatchTask.create(
                entity.getCampaignId(),
                entity.getShardNo(),
                entity.getStartOffset(),
                entity.getBatchSize()
        );
        task.restore(
                entity.getId(),
                DispatchTaskStatus.valueOf(entity.getStatus()),
                entity.getRetryCount(),
                entity.getLastError(),
                entity.getNextRetryAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
        return task;
    }
}
