package com.future.message.domain.model.message;

public class Recipient {
    private final String userId;
    private final String deviceToken;
    private final String platform;
    private final ChannelType channelType;

    public Recipient(String userId, String deviceToken, ChannelType channelType) {
        this(userId, deviceToken, null, channelType);
    }

    public Recipient(String userId, String deviceToken, String platform, ChannelType channelType) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (channelType == null) {
            throw new IllegalArgumentException("Channel type cannot be null");
        }

        this.userId = userId;
        this.deviceToken = deviceToken;
        this.platform = platform;
        this.channelType = channelType;

        if (isPushChannel() && (deviceToken == null || deviceToken.isEmpty())) {
            throw new IllegalArgumentException("Device token is required for push channels");
        }
    }

    private boolean isPushChannel() {
        return channelType == ChannelType.PUSH_FCM || channelType == ChannelType.PUSH_APNS;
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
}
