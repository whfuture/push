package com.future.message.domain.model.message;

import java.util.Map;

public class MessageContent {
    private final String title;
    private final String body;
    private final Map<String, Object> data;
    private final String imageUrl;

    public MessageContent(String title, String body, Map<String, Object> data) {
        this(title, body, data, null);
    }

    public MessageContent(String title, String body, Map<String, Object> data, String imageUrl) {
        if (body == null || body.isEmpty()) {
            throw new IllegalArgumentException("Message body cannot be empty");
        }
        this.title = title;
        this.body = body;
        this.data = data;
        this.imageUrl = imageUrl;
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
}
