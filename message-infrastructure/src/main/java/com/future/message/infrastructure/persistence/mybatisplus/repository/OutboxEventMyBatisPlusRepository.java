package com.future.message.infrastructure.persistence.mybatisplus.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.future.message.domain.model.campaign.OutboxEvent;
import com.future.message.domain.model.campaign.OutboxStatus;
import com.future.message.domain.repository.OutboxEventRepository;
import com.future.message.infrastructure.persistence.mybatisplus.entity.OutboxEventEntity;
import com.future.message.infrastructure.persistence.mybatisplus.mapper.OutboxEventMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Repository
@Profile("prod")
public class OutboxEventMyBatisPlusRepository implements OutboxEventRepository {
    private final OutboxEventMapper outboxEventMapper;

    public OutboxEventMyBatisPlusRepository(OutboxEventMapper outboxEventMapper) {
        this.outboxEventMapper = outboxEventMapper;
    }

    @Override
    public void saveBatch(List<OutboxEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        for (OutboxEvent event : events) {
            outboxEventMapper.insert(toEntity(event));
        }
    }

    @Override
    public List<OutboxEvent> findPublishableEvents(int limit) {
        LambdaQueryWrapper<OutboxEventEntity> wrapper = new LambdaQueryWrapper<OutboxEventEntity>()
                .in(OutboxEventEntity::getStatus, Arrays.asList(OutboxStatus.NEW.name(), OutboxStatus.FAILED.name()))
                .le(OutboxEventEntity::getNextRetryAt, LocalDateTime.now())
                .orderByAsc(OutboxEventEntity::getId)
                .last("LIMIT " + limit);
        List<OutboxEventEntity> rows = outboxEventMapper.selectList(wrapper);
        List<OutboxEvent> result = new ArrayList<OutboxEvent>();
        for (OutboxEventEntity row : rows) {
            result.add(toDomain(row));
        }
        return result;
    }

    @Override
    public void update(OutboxEvent event) {
        outboxEventMapper.updateById(toEntity(event));
    }

    private OutboxEventEntity toEntity(OutboxEvent event) {
        OutboxEventEntity entity = new OutboxEventEntity();
        entity.setId(event.getId());
        entity.setEventKey(event.getEventKey());
        entity.setTopic(event.getTopic());
        entity.setPayload(event.getPayload());
        entity.setStatus(event.getStatus().name());
        entity.setRetryCount(event.getRetryCount());
        entity.setNextRetryAt(event.getNextRetryAt());
        entity.setCreatedAt(event.getCreatedAt());
        entity.setPublishedAt(event.getPublishedAt());
        return entity;
    }

    private OutboxEvent toDomain(OutboxEventEntity entity) {
        OutboxEvent event = OutboxEvent.create(entity.getTopic(), entity.getPayload());
        event.restore(
                entity.getId(),
                entity.getEventKey(),
                OutboxStatus.valueOf(entity.getStatus()),
                entity.getRetryCount(),
                entity.getNextRetryAt(),
                entity.getCreatedAt(),
                entity.getPublishedAt()
        );
        return event;
    }
}
