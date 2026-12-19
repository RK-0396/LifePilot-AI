package com.lifepilot.controller;

import com.lifepilot.agent.PersonalAssistantAgent;
import com.lifepilot.dto.ChatMessageResponse;
import com.lifepilot.dto.ChatRequest;
import com.lifepilot.dto.ChatResponse;
import com.lifepilot.service.ChatHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/assistant")
@Tag(name = "Assistant")
public class ChatController {

    private final PersonalAssistantAgent agent;
    private final ChatHistoryService chatHistory;

    public ChatController(PersonalAssistantAgent agent, ChatHistoryService chatHistory) {
        this.agent = agent;
        this.chatHistory = chatHistory;
    }

    @PostMapping("/chat")
    @Operation(summary = "Send a natural-language message to the LifePilot agent")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return new ChatResponse(agent.chat(request.message()));
    }

    @GetMapping("/history")
    @Operation(summary = "Recent conversation history, oldest first")
    public List<ChatMessageResponse> history(@RequestParam(defaultValue = "50") int limit) {
        return chatHistory.recentMessages(Math.clamp(limit, 1, 200)).stream()
                .map(ChatMessageResponse::from)
                .toList();
    }
}
