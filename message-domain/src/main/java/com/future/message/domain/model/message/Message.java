package com.future.message.domain.model.message;

import com.future.message.domain.event.*;
import com.future.message.domain.exception.InvalidMessageStateException;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Getter
public class Message {
    private static final AtomicLong ID_SEQUENCE = new AtomicLong(1L);

    private Long id;
    private Recipient recipient;
    private MessageContent content;
    private MessageMetadata metadata;
    private SendRecord sendRecord;
    private ReadStatus readStatus;
    private MessageStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private final List<DomainEvent> domainEvents = new ArrayList<DomainEvent>();

    private Message() {
    }

    public static Message create(Recipient recipient, MessageContent content, MessageMetadata metadata) {
        Message message = new Message();
        message.id = ID_SEQUENCE.getAndIncrement();
        message.recipient = recipient;
        message.content = content;
        message.metadata = metadata != null ? metadata : new MessageMetadata(null, null, null, null);
        message.sendRecord = SendRecord.initial();
        message.readStatus = ReadStatus.unread();
        message.status = MessageStatus.PENDING;
        message.createdAt = LocalDateTime.now();
        message.updatedAt = LocalDateTime.now();

        message.domainEvents.add(new MessageCreatedEvent(message.id, recipient.getUserId(), recipient.getChannelType()));
        return message;
    }

    public static Message createFromTemplate(Recipient recipient, MessageContent content, MessageMetadata metadata, String templateId) {
        Message message = create(recipient, content, metadata);
        MessageMetadata source = metadata != null ? metadata : new MessageMetadata(null, null, null, null);
        message.metadata = MessageMetadata.builder()
                .priority(source.getPriority())
                .expireAt(source.getExpireAt())
                .category(source.getCategory())
                .templateId(templateId)
                .tags(source.getTags())
                .build();
        return message;
    }

    public void recordSendSuccess(String providerMessageId) {
        this.sendRecord = sendRecord.recordSuccess(providerMessageId);
        this.status = MessageStatus.SENT;
        this.updatedAt = LocalDateTime.now();
        this.domainEvents.add(new MessageSentEvent(id, recipient.getUserId(), recipient.getChannelType().name(), providerMessageId));
    }

    public void recordSendFailure(String failureReason) {
        this.sendRecord = sendRecord.recordFailure(failureReason);
        this.status = MessageStatus.FAILED;
        this.updatedAt = LocalDateTime.now();
        this.domainEvents.add(new MessageSendFailedEvent(id, recipient.getUserId(),
                recipient.getChannelType().name(), failureReason, this.sendRecord.getRetryCount()));
    }

    public void markRead() {
        if (recipient.getChannelType() != ChannelType.IN_APP) {
            throw new InvalidMessageStateException("Only IN_APP messages can be marked as read");
        }
        if (!readStatus.isRead()) {
            this.readStatus = ReadStatus.read();
            this.updatedAt = LocalDateTime.now();
            this.domainEvents.add(new MessageReadEvent(id, recipient.getUserId()));
        }
    }

    public void revoke() {
        if (this.status != MessageStatus.REVOKED) {
            this.status = MessageStatus.REVOKED;
            this.updatedAt = LocalDateTime.now();
            this.domainEvents.add(new MessageRevokedEvent(id, recipient.getUserId()));
        }
    }

    public void expire() {
        if (this.status != MessageStatus.EXPIRED) {
            this.status = MessageStatus.EXPIRED;
            this.updatedAt = LocalDateTime.now();
            this.domainEvents.add(new MessageExpiredEvent(id, recipient.getUserId()));
        }
    }

    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = new ArrayList<DomainEvent>(domainEvents);
        domainEvents.clear();
        return events;
    }

    public boolean isReadByUser() {
        return readStatus.isRead();
    }

    public void setId(Long id) {
        this.id = id;
    }
}
