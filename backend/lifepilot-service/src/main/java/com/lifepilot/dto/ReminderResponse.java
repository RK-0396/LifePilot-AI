package com.lifepilot.dto;

import com.lifepilot.entity.Reminder;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

public record ReminderResponse(
        UUID id,
        String title,
        OffsetDateTime reminderTime,
        boolean notified,
        Instant notifiedAt,
        Instant createdAt) {

    public static ReminderResponse from(Reminder reminder, ZoneId zone) {
        return new ReminderResponse(reminder.getId(), reminder.getTitle(),
                reminder.getReminderTime().atZone(zone).toOffsetDateTime(),
                reminder.isNotified(), reminder.getNotifiedAt(), reminder.getCreatedAt());
    }
}
