package com.future.message.api.dto;

import javax.validation.constraints.NotBlank;

public class MarkReadRequest {
    @NotBlank
    private String userId;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
