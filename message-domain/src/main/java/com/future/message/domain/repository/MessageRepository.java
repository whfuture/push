package com.future.message.domain.repository;

import com.future.message.domain.model.message.Message;

import java.util.List;
import java.util.Optional;

public interface MessageRepository {
    Message save(Message message);

    Optional<Message> findById(Long id);

    List<Message> findByUserId(String userId);
}
