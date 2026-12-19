package com.lifepilot.dto;

import com.lifepilot.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank @Size(max = 255) String title,
        String description,
        LocalDate dueDate,
        TaskStatus status) {
}
