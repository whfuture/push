package com.future.message.domain.model.campaign;

import com.future.message.domain.model.message.ChannelType;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class DispatchTaskPayload {
    private final Long campaignId;
    private final Integer shardNo;
    private final Long startOffset;
    private final Integer batchSize;
    private final ChannelType channelType;
    private final String title;
    private final String body;

    public DispatchTaskPayload(Long campaignId, Integer shardNo, Long startOffset, Integer batchSize,
                               ChannelType channelType, String title, String body) {
        this.campaignId = campaignId;
        this.shardNo = shardNo;
        this.startOffset = startOffset;
        this.batchSize = batchSize;
        this.channelType = channelType;
        this.title = title;
        this.body = body;
    }

    public String serialize() {
        String encodedTitle = encode(title);
        String encodedBody = encode(body);
        return campaignId + "|" + shardNo + "|" + startOffset + "|" + batchSize + "|" + channelType.name()
                + "|" + encodedTitle + "|" + encodedBody;
    }

    public static DispatchTaskPayload deserialize(String text) {
        String[] parts = text.split("\\|", -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Invalid dispatch payload: " + text);
        }
        return new DispatchTaskPayload(
                Long.valueOf(parts[0]),
                Integer.valueOf(parts[1]),
                Long.valueOf(parts[2]),
                Integer.valueOf(parts[3]),
                ChannelType.valueOf(parts[4]),
                decode(parts[5]),
                decode(parts[6])
        );
    }

    private static String encode(String value) {
        String source = value == null ? "" : value;
        return Base64.getEncoder().encodeToString(source.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        byte[] decoded = Base64.getDecoder().decode(value);
        return new String(decoded, StandardCharsets.UTF_8);
    }

    public Long getCampaignId() {
        return campaignId;
    }

    public Integer getShardNo() {
        return shardNo;
    }

    public Long getStartOffset() {
        return startOffset;
    }

    public Integer getBatchSize() {
        return batchSize;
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
}
