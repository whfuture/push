package com.future.message.domain;

import com.future.message.domain.event.DomainEvent;
import com.future.message.domain.event.MessageCreatedEvent;
import com.future.message.domain.event.MessageReadEvent;
import com.future.message.domain.event.MessageSentEvent;
import com.future.message.domain.exception.InvalidMessageStateException;
import com.future.message.domain.model.message.ChannelType;
import com.future.message.domain.model.message.Message;
import com.future.message.domain.model.message.MessageCategory;
import com.future.message.domain.model.message.MessageContent;
import com.future.message.domain.model.message.MessageMetadata;
import com.future.message.domain.model.message.MessagePriority;
import com.future.message.domain.model.message.Recipient;
import com.future.message.domain.model.message.SendStatus;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageTest {

    @Test
    void create_push_message_raises_created_event() {
        Message message = createFcmMessage();

        List<DomainEvent> events = message.pullDomainEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof MessageCreatedEvent);
        assertEquals(ChannelType.PUSH_FCM, ((MessageCreatedEvent) events.get(0)).getChannelType());
    }

    @Test
    void record_send_success_transitions_to_sent() {
        Message message = createFcmMessage();
        message.pullDomainEvents();

        message.recordSendSuccess("fcm-msg-id-123");

        assertEquals(SendStatus.SENT, message.getSendRecord().getStatus());
        assertEquals("fcm-msg-id-123", message.getSendRecord().getProviderMessageId());

        List<DomainEvent> events = message.pullDomainEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof MessageSentEvent);
    }

    @Test
    void record_send_failure_transitions_to_failed() {
        Message message = createFcmMessage();
        message.pullDomainEvents();

        message.recordSendFailure("Invalid device token");

        assertEquals(SendStatus.FAILED, message.getSendRecord().getStatus());
        assertEquals("Invalid device token", message.getSendRecord().getFailureReason());
    }

    @Test
    void mark_read_on_in_app_message_is_idempotent() {
        Message message = Message.create(
                new Recipient("user-1", null, ChannelType.IN_APP),
                new MessageContent("Hello", "World", null),
                new MessageMetadata(MessagePriority.NORMAL, null, MessageCategory.SYSTEM, null)
        );
        message.pullDomainEvents();

        message.markRead();
        message.markRead();

        assertTrue(message.isReadByUser());
        List<DomainEvent> events = message.pullDomainEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof MessageReadEvent);
    }

    @Test
    void mark_read_on_push_message_throws_exception() {
        Message message = createFcmMessage();
        assertThrows(InvalidMessageStateException.class, message::markRead);
    }

    @Test
    void pull_domain_events_clears_the_list() {
        Message message = createFcmMessage();

        List<DomainEvent> first = message.pullDomainEvents();
        List<DomainEvent> second = message.pullDomainEvents();

        assertEquals(1, first.size());
        assertEquals(0, second.size());
    }

    @Test
    void recipient_requires_device_token_for_push() {
        assertThrows(IllegalArgumentException.class, () ->
                new Recipient("user-1", null, ChannelType.PUSH_FCM)
        );
    }

    @Test
    void message_content_requires_body() {
        assertThrows(IllegalArgumentException.class, () ->
                new MessageContent("Title", "", new HashMap<String, Object>())
        );
    }

    private Message createFcmMessage() {
        return Message.create(
                new Recipient("user-1", "device-token", ChannelType.PUSH_FCM),
                new MessageContent("Title", "Body", new HashMap<String, Object>()),
                new MessageMetadata(MessagePriority.NORMAL, null, MessageCategory.SYSTEM, null)
        );
    }
}
