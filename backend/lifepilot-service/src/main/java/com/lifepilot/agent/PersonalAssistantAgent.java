package com.lifepilot.agent;

import com.lifepilot.config.LifePilotProperties;
import com.lifepilot.entity.ChatMessage;
import com.lifepilot.entity.ChatRole;
import com.lifepilot.service.ChatHistoryService;
import com.lifepilot.tools.ExpenseTools;
import com.lifepilot.tools.HistoryTools;
import com.lifepilot.tools.NotesTools;
import com.lifepilot.tools.ReminderTools;
import com.lifepilot.tools.TaskTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * The single LifePilot agent. The LLM decides which tool to call; the tools validate input and delegate to the
 * service layer, which applies business rules and persists data.
 */
@Service
public class PersonalAssistantAgent {

    private static final Logger log = LoggerFactory.getLogger(PersonalAssistantAgent.class);

    static final String SYSTEM_PROMPT = """
            You are LifePilot, a personal AI assistant.

            Your responsibilities:
            - Manage personal tasks.
            - Manage reminders.
            - Save and retrieve personal notes.
            - Track expenses and summarize spending.

            Rules:
            - Use tools for every read or write of the user's data.
            - Never claim an action succeeded unless a tool result confirms it.
            - Do not invent stored information; if a tool returns nothing, say so.
            - Ask for clarification when required details are missing, for example a reminder without a subject
              or a time. Do not guess.
            - A single request may need several tool calls; perform all of them.
            - Use ISO formats for tool inputs: yyyy-MM-dd for dates, yyyy-MM-ddTHH:mm for date-times, yyyy-MM for months.
            - Resolve relative dates ("tomorrow", "this week", "two hours before") from the current date-time below.
              A week runs Monday to Sunday.
            - Do not create duplicate tasks or reminders.
            - Never expose internal ids unless the user asks for them.
            - Amounts are in %s unless the user says otherwise.
            - Keep answers short and friendly.

            Current date-time: %s (%s, timezone %s).
            """;

    private final ChatClient chatClient;
    private final ChatHistoryService chatHistory;
    private final List<Object> tools;
    private final LifePilotProperties properties;
    private final Clock clock;

    public PersonalAssistantAgent(ChatClient chatClient, ChatHistoryService chatHistory, TaskTools taskTools,
                                  ReminderTools reminderTools, NotesTools notesTools, ExpenseTools expenseTools,
                                  HistoryTools historyTools, LifePilotProperties properties, Clock clock) {
        this.chatClient = chatClient;
        this.chatHistory = chatHistory;
        this.tools = List.of(taskTools, reminderTools, notesTools, expenseTools, historyTools);
        this.properties = properties;
        this.clock = clock;
    }

    public String chat(String message) {
        List<Message> history = chatHistory.recentMessages(properties.chat().historySize()).stream()
                .map(PersonalAssistantAgent::toMessage)
                .toList();
        chatHistory.save(ChatRole.USER, message);

        String response;
        try {
            response = chatClient.prompt()
                    .system(systemPrompt())
                    .messages(history)
                    .user(message)
                    .tools(tools.toArray())
                    .call()
                    .content();
        } catch (RuntimeException ex) {
            log.error("LLM call failed", ex);
            return "Sorry, something went wrong while talking to the AI service. Some changes may already "
                    + "have been saved, so please check your tasks, reminders, notes and expenses before trying "
                    + "again. If this keeps happening, check the OpenAI configuration.";
        }
        if (response == null || response.isBlank()) {
            response = "Sorry, I don't have a response for that.";
        }
        chatHistory.save(ChatRole.ASSISTANT, response);
        return response;
    }

    String systemPrompt() {
        ZonedDateTime now = ZonedDateTime.now(clock).withZoneSameInstant(properties.zoneId());
        return SYSTEM_PROMPT.formatted(
                properties.currency(),
                now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")),
                now.getDayOfWeek(),
                properties.zoneId());
    }

    private static Message toMessage(ChatMessage message) {
        return message.getRole() == ChatRole.USER
                ? new UserMessage(message.getMessage())
                : new AssistantMessage(message.getMessage());
    }
}
