package com.future.message.application.service;

import com.future.message.application.command.MarkMessageReadCommand;
import com.future.message.application.command.SendMessageCommand;
import com.future.message.domain.model.message.Message;
import com.future.message.domain.model.message.MessageContent;
import com.future.message.domain.model.message.MessageMetadata;
import com.future.message.domain.model.message.Recipient;
import com.future.message.domain.repository.MessageRepository;
import com.future.message.domain.service.DomainEventPublisher;
import com.future.message.domain.service.MessageSender;
import com.future.message.domain.service.MessageSenderResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageApplicationService {
    private final MessageRepository messageRepository;
    private final MessageSender messageSender;
    private final DomainEventPublisher domainEventPublisher;

    public MessageApplicationService(MessageRepository messageRepository,
                                     MessageSender messageSender,
                                     DomainEventPublisher domainEventPublisher) {
        this.messageRepository = messageRepository;
        this.messageSender = messageSender;
        this.domainEventPublisher = domainEventPublisher;
    }

    public Long sendMessage(SendMessageCommand command) {
        Message message = buildMessage(command);

        messageRepository.save(message);
        publishEvents(message);

        MessageSenderResult sendResult = messageSender.send(message);
        if (sendResult.isSuccess()) {
            message.recordSendSuccess(sendResult.getProviderMessageId());
        } else {
            message.recordSendFailure(sendResult.getFailureReason());
        }

        messageRepository.save(message);
        publishEvents(message);

        return message.getId();
    }

    public void markAsRead(MarkMessageReadCommand command) {
        Message message = messageRepository.findById(command.getMessageId())
                .orElseThrow(() -> new IllegalArgumentException("Message not found: " + command.getMessageId()));

        if (!message.getRecipient().getUserId().equals(command.getUserId())) {
            throw new IllegalArgumentException("Message does not belong to user: " + command.getUserId());
        }

        message.markRead();
        messageRepository.save(message);
        publishEvents(message);
    }

    public List<Message> listByUser(String userId) {
        return messageRepository.findByUserId(userId);
    }

    private Message buildMessage(SendMessageCommand command) {
        Recipient recipient = new Recipient(
                command.getUserId(),
                command.getDeviceToken(),
                command.getPlatform(),
                command.getChannelType()
        );

        MessageContent content = new MessageContent(
                command.getTitle(),
                command.getBody(),
                command.getData(),
                command.getImageUrl()
        );

        MessageMetadata metadata = new MessageMetadata(
                command.getPriority(),
                command.getExpireAt(),
                command.getCategory(),
                command.getTemplateId()
        );

        if (command.getTemplateId() != null && !command.getTemplateId().trim().isEmpty()) {
            return Message.createFromTemplate(recipient, content, metadata, command.getTemplateId());
        }
        return Message.create(recipient, content, metadata);
    }

    private void publishEvents(Message message) {
        domainEventPublisher.publish(message.pullDomainEvents());
    }
}
