package com.future.message.api.controller;

import com.future.message.api.dto.ApiResponse;
import com.future.message.api.dto.MarkReadRequest;
import com.future.message.api.dto.MessageResponse;
import com.future.message.api.dto.SendMessageRequest;
import com.future.message.application.command.MarkMessageReadCommand;
import com.future.message.application.command.SendMessageCommand;
import com.future.message.application.service.MessageApplicationService;
import com.future.message.domain.model.message.Message;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    private final MessageApplicationService messageApplicationService;

    public MessageController(MessageApplicationService messageApplicationService) {
        this.messageApplicationService = messageApplicationService;
    }

    @PostMapping
    public ApiResponse<Long> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        SendMessageCommand command = new SendMessageCommand(
                request.getUserId(),
                request.getDeviceToken(),
                request.getPlatform(),
                request.getChannelType(),
                request.getTitle(),
                request.getBody(),
                request.getData(),
                request.getImageUrl(),
                request.getPriority(),
                request.getExpireAt(),
                request.getCategory(),
                request.getTemplateId()
        );
        Long messageId = messageApplicationService.sendMessage(command);
        return ApiResponse.success(messageId);
    }

    @PostMapping("/{messageId}/read")
    public ApiResponse<Void> markRead(@PathVariable("messageId") Long messageId,
                                      @Valid @RequestBody MarkReadRequest request) {
        messageApplicationService.markAsRead(new MarkMessageReadCommand(messageId, request.getUserId()));
        return ApiResponse.success(null);
    }

    @GetMapping("/users/{userId}")
    public ApiResponse<List<MessageResponse>> listByUser(@PathVariable("userId") String userId) {
        List<Message> messages = messageApplicationService.listByUser(userId);
        List<MessageResponse> response = new ArrayList<MessageResponse>();
        for (Message message : messages) {
            response.add(toResponse(message));
        }
        return ApiResponse.success(response);
    }

    private MessageResponse toResponse(Message message) {
        MessageResponse response = new MessageResponse();
        response.setId(message.getId());
        response.setUserId(message.getRecipient().getUserId());
        response.setChannelType(message.getRecipient().getChannelType());
        response.setStatus(message.getStatus());
        response.setRead(message.isReadByUser());
        response.setCreatedAt(message.getCreatedAt());
        response.setUpdatedAt(message.getUpdatedAt());
        response.setTitle(message.getContent().getTitle());
        response.setBody(message.getContent().getBody());
        return response;
    }
}
