package com.lifepilot.dto;

import com.lifepilot.entity.ChatMessage;
import com.lifepilot.entity.ChatRole;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageResponse(UUID id, ChatRole role, String message, Instant createdAt) {

    public static ChatMessageResponse from(ChatMessage message) {
        return new ChatMessageResponse(message.getId(), message.getRole(), message.getMessage(), message.getCreatedAt());
    }
}
