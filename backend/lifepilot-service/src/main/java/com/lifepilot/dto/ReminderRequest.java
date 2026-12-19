package com.lifepilot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * @param reminderTime local date-time in the configured LifePilot timezone, e.g. 2026-12-20T20:00
 */
public record ReminderRequest(
        @NotBlank @Size(max = 255) String title,
        @NotNull LocalDateTime reminderTime) {
}
