package com.lifepilot.service;

import com.lifepilot.entity.ChatMessage;
import com.lifepilot.entity.ChatRole;
import com.lifepilot.repository.ChatMessageRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class ChatHistoryService {

    private final ChatMessageRepository repository;
    private final CurrentUserService currentUser;
    private final Clock clock;

    public ChatHistoryService(ChatMessageRepository repository, CurrentUserService currentUser, Clock clock) {
        this.repository = repository;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public ChatMessage save(ChatRole role, String message) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setUserId(currentUser.currentUserId());
        chatMessage.setRole(role);
        chatMessage.setMessage(message);
        chatMessage.setCreatedAt(clock.instant());
        return repository.save(chatMessage);
    }

    /**
     * Returns the latest {@code limit} messages in chronological order.
     */
    @Transactional(readOnly = true)
    public List<ChatMessage> recentMessages(int limit) {
        List<ChatMessage> latestFirst = repository.findByUserIdOrderByCreatedAtDesc(
                currentUser.currentUserId(), PageRequest.of(0, limit));
        List<ChatMessage> chronological = new ArrayList<>(latestFirst);
        Collections.reverse(chronological);
        return chronological;
    }
}
