package com.future.message.domain.model.message;

import java.time.LocalDateTime;

public class ReadStatus {
    private final boolean read;
    private final LocalDateTime readAt;

    private ReadStatus(boolean read, LocalDateTime readAt) {
        this.read = read;
        this.readAt = readAt;
    }

    public static ReadStatus unread() {
        return new ReadStatus(false, null);
    }

    public static ReadStatus read() {
        return new ReadStatus(true, LocalDateTime.now());
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }
}
