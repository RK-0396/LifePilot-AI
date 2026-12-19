package com.lifepilot.dto;

import com.lifepilot.entity.Task;
import com.lifepilot.entity.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        String title,
        String description,
        LocalDate dueDate,
        TaskStatus status,
        Instant createdAt,
        Instant completedAt) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(), task.getDueDate(),
                task.getStatus(), task.getCreatedAt(), task.getCompletedAt());
    }
}
