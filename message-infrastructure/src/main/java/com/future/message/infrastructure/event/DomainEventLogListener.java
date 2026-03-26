package com.future.message.infrastructure.event;

import com.future.message.domain.event.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class DomainEventLogListener {
    private static final Logger log = LoggerFactory.getLogger(DomainEventLogListener.class);

    @EventListener
    public void onDomainEvent(DomainEvent event) {
        log.info("Domain event: type={}, messageId={}, userId={}, at={}",
                event.getClass().getSimpleName(),
                event.getMessageId(),
                event.getUserId(),
                event.getTimestamp());
    }
}
