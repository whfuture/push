package com.future.message.infrastructure.persistence;

import com.future.message.domain.model.message.Message;
import com.future.message.domain.repository.MessageRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryMessageRepository implements MessageRepository {
    private final ConcurrentMap<Long, Message> storage = new ConcurrentHashMap<Long, Message>();
    private final AtomicLong sequence = new AtomicLong(1L);

    @Override
    public Message save(Message message) {
        if (message.getId() == null) {
            message.setId(sequence.getAndIncrement());
        }
        storage.put(message.getId(), message);
        return message;
    }

    @Override
    public Optional<Message> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Message> findByUserId(String userId) {
        List<Message> result = new ArrayList<Message>();
        for (Message message : storage.values()) {
            if (message.getRecipient().getUserId().equals(userId)) {
                result.add(message);
            }
        }
        return result;
    }
}
