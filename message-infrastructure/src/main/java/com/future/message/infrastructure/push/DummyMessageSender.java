package com.future.message.infrastructure.push;

import com.future.message.domain.model.message.ChannelType;
import com.future.message.domain.model.message.Message;
import com.future.message.domain.service.MessageSender;
import com.future.message.domain.service.MessageSenderResult;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DummyMessageSender implements MessageSender {
    @Override
    public MessageSenderResult send(Message message) {
        if (message.getRecipient().getChannelType() != ChannelType.IN_APP) {
            String token = message.getRecipient().getDeviceToken();
            if (token != null && token.contains("fail")) {
                return MessageSenderResult.failure("Simulated push failure for token: " + token);
            }
        }
        return MessageSenderResult.success("mock-" + UUID.randomUUID().toString().replace("-", ""));
    }
}
