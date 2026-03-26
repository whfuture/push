package com.future.message.application.service;

import com.future.message.domain.model.campaign.OutboxEvent;
import com.future.message.domain.repository.OutboxEventRepository;
import com.future.message.domain.service.DispatchEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Profile("prod")
public class OutboxRelayApplicationService {
    private static final Logger log = LoggerFactory.getLogger(OutboxRelayApplicationService.class);

    private final OutboxEventRepository outboxEventRepository;
    private final DispatchEventPublisher dispatchEventPublisher;

    public OutboxRelayApplicationService(OutboxEventRepository outboxEventRepository,
                                         DispatchEventPublisher dispatchEventPublisher) {
        this.outboxEventRepository = outboxEventRepository;
        this.dispatchEventPublisher = dispatchEventPublisher;
    }

    @Transactional(rollbackFor = Exception.class)
    public int relay(int batchSize) {
        List<OutboxEvent> events = outboxEventRepository.findPublishableEvents(batchSize);
        for (OutboxEvent event : events) {
            try {
                dispatchEventPublisher.publish(event.getTopic(), event.getEventKey(), event.getPayload());
                event.markPublished();
            } catch (Exception ex) {
                log.error("Outbox publish failed, eventKey={}", event.getEventKey(), ex);
                event.markFailed();
            }
            outboxEventRepository.update(event);
        }
        return events.size();
    }
}
