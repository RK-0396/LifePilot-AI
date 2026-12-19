package com.lifepilot.controller;

import com.lifepilot.config.LifePilotProperties;
import com.lifepilot.dto.ReminderRequest;
import com.lifepilot.dto.ReminderResponse;
import com.lifepilot.entity.Reminder;
import com.lifepilot.service.ReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reminders")
@Tag(name = "Reminders")
public class ReminderController {

    private final ReminderService reminderService;
    private final ZoneId zone;

    public ReminderController(ReminderService reminderService, LifePilotProperties properties) {
        this.reminderService = reminderService;
        this.zone = properties.zoneId();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a reminder; reminderTime is local time in the configured timezone")
    public ReminderResponse create(@Valid @RequestBody ReminderRequest request) {
        return toResponse(reminderService.createReminder(request.title(), request.reminderTime()));
    }

    @GetMapping
    @Operation(summary = "List all reminders")
    public List<ReminderResponse> all() {
        return reminderService.getAllReminders().stream().map(this::toResponse).toList();
    }

    @GetMapping("/upcoming")
    @Operation(summary = "List reminders that have not fired yet")
    public List<ReminderResponse> upcoming() {
        return reminderService.getUpcomingReminders().stream().map(this::toResponse).toList();
    }

    @GetMapping("/notifications")
    @Operation(summary = "Reminders delivered in the last N minutes (in-app notifications)")
    public List<ReminderResponse> notifications(@RequestParam(defaultValue = "60") long minutes) {
        return reminderService.getRecentNotifications(Duration.ofMinutes(Math.clamp(minutes, 1, 10080)))
                .stream().map(this::toResponse).toList();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        reminderService.deleteReminder(id);
    }

    private ReminderResponse toResponse(Reminder reminder) {
        return ReminderResponse.from(reminder, zone);
    }
}
