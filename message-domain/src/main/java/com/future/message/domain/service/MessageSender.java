package com.future.message.domain.service;

import com.future.message.domain.model.message.Message;

public interface MessageSender {
    MessageSenderResult send(Message message);
}
