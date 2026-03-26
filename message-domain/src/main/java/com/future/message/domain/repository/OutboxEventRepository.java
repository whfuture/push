package com.future.message.domain.repository;

import com.future.message.domain.model.campaign.OutboxEvent;

import java.util.List;

public interface OutboxEventRepository {
    void saveBatch(List<OutboxEvent> events);

    List<OutboxEvent> findPublishableEvents(int limit);

    void update(OutboxEvent event);
}
