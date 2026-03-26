package com.future.message.domain.model.message;

import java.time.LocalDateTime;
import java.util.Map;

public class MessageMetadata {
    private final MessagePriority priority;
    private final LocalDateTime expireAt;
    private final MessageCategory category;
    private final String templateId;
    private final Map<String, String> tags;

    public MessageMetadata(MessagePriority priority, LocalDateTime expireAt,
                          MessageCategory category, String templateId) {
        this(priority, expireAt, category, templateId, null);
    }

    public MessageMetadata(MessagePriority priority, LocalDateTime expireAt,
                          MessageCategory category, String templateId, Map<String, String> tags) {
        this.priority = priority != null ? priority : MessagePriority.NORMAL;
        this.expireAt = expireAt;
        this.category = category != null ? category : MessageCategory.SYSTEM;
        this.templateId = templateId;
        this.tags = tags;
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

    public Map<String, String> getTags() {
        return tags;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private MessagePriority priority;
        private LocalDateTime expireAt;
        private MessageCategory category;
        private String templateId;
        private Map<String, String> tags;

        public Builder priority(MessagePriority priority) {
            this.priority = priority;
            return this;
        }

        public Builder expireAt(LocalDateTime expireAt) {
            this.expireAt = expireAt;
            return this;
        }

        public Builder category(MessageCategory category) {
            this.category = category;
            return this;
        }

        public Builder templateId(String templateId) {
            this.templateId = templateId;
            return this;
        }

        public Builder tags(Map<String, String> tags) {
            this.tags = tags;
            return this;
        }

        public MessageMetadata build() {
            return new MessageMetadata(priority, expireAt, category, templateId, tags);
        }
    }
}
