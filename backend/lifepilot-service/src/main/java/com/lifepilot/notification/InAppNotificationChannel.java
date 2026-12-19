package com.lifepilot.notification;

import com.lifepilot.entity.Reminder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * In-app delivery: once a reminder is marked notified, the UI picks it up from
 * {@code GET /api/v1/reminders/notifications}. This channel only logs the event.
 */
@Component
public class InAppNotificationChannel implements NotificationChannel {

    private static final Logger log = LoggerFactory.getLogger(InAppNotificationChannel.class);

    @Override
    public void send(Reminder reminder) {
        log.info("Reminder due for user {}: {}", reminder.getUserId(), reminder.getTitle());
    }
}
