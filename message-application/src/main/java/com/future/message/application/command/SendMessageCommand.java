package com.future.message.application.command;

import com.future.message.domain.model.message.ChannelType;
import com.future.message.domain.model.message.MessageCategory;
import com.future.message.domain.model.message.MessagePriority;

import java.time.LocalDateTime;
import java.util.Map;

public class SendMessageCommand {
    private final String userId;
    private final String deviceToken;
    private final String platform;
    private final ChannelType channelType;
    private final String title;
    private final String body;
    private final Map<String, Object> data;
    private final String imageUrl;
    private final MessagePriority priority;
    private final LocalDateTime expireAt;
    private final MessageCategory category;
    private final String templateId;

    public SendMessageCommand(String userId, String deviceToken, String platform, ChannelType channelType,
                              String title, String body, Map<String, Object> data, String imageUrl,
                              MessagePriority priority, LocalDateTime expireAt, MessageCategory category,
                              String templateId) {
        this.userId = userId;
        this.deviceToken = deviceToken;
        this.platform = platform;
        this.channelType = channelType;
        this.title = title;
        this.body = body;
        this.data = data;
        this.imageUrl = imageUrl;
        this.priority = priority;
        this.expireAt = expireAt;
        this.category = category;
        this.templateId = templateId;
    }

    public String getUserId() {
        return userId;
    }

    public String getDeviceToken() {
        return deviceToken;
    }

    public String getPlatform() {
        return platform;
    }

    public ChannelType getChannelType() {
        return channelType;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public MessagePriority getPriority() {
        return priority;
    }

    public LocalDateTime getExpireAt() {
        return expireAt;
    }

    public MessageCategory getCategory() {
        return category;
    }

    public String getTemplateId() {
        return templateId;
    }
}
