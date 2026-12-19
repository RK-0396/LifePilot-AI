package com.lifepilot.service;

import com.lifepilot.config.LifePilotProperties;
import com.lifepilot.entity.Reminder;
import com.lifepilot.exception.ResourceNotFoundException;
import com.lifepilot.notification.NotificationChannel;
import com.lifepilot.repository.ReminderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);
    private static final int CLAIM_BATCH_SIZE = 50;

    private final ReminderRepository repository;
    private final CurrentUserService currentUser;
    private final List<NotificationChannel> channels;
    private final Clock clock;
    private final ZoneId zone;

    public ReminderService(ReminderRepository repository, CurrentUserService currentUser,
                           List<NotificationChannel> channels, Clock clock, LifePilotProperties properties) {
        this.repository = repository;
        this.currentUser = currentUser;
        this.channels = channels;
        this.clock = clock;
        this.zone = properties.zoneId();
    }

    /**
     * @param localTime date-time in the configured LifePilot timezone
     */
    public Reminder createReminder(String title, LocalDateTime localTime) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Reminder title is required");
        }
        if (localTime == null) {
            throw new IllegalArgumentException("Reminder time is required");
        }
        Instant reminderTime = localTime.atZone(zone).toInstant();
        if (reminderTime.isBefore(clock.instant())) {
            throw new IllegalArgumentException("Reminder time " + localTime + " is in the past");
        }
        UUID userId = currentUser.currentUserId();
        String trimmedTitle = title.trim();
        if (repository.existsByUserIdAndTitleIgnoreCaseAndReminderTime(userId, trimmedTitle, reminderTime)) {
            throw new IllegalArgumentException("A reminder with the same title and time already exists");
        }

        Reminder reminder = new Reminder();
        reminder.setUserId(userId);
        reminder.setTitle(trimmedTitle);
        reminder.setReminderTime(reminderTime);
        reminder.setNotified(false);
        reminder.setCreatedAt(clock.instant());
        return repository.save(reminder);
    }

    @Transactional(readOnly = true)
    public List<Reminder> getAllReminders() {
        return repository.findByUserIdOrderByReminderTimeAsc(currentUser.currentUserId());
    }

    @Transactional(readOnly = true)
    public List<Reminder> getUpcomingReminders() {
        return repository.findByUserIdAndNotifiedFalseOrderByReminderTimeAsc(currentUser.currentUserId());
    }

    /**
     * Reminders delivered within the given window; the UI polls this to show in-app notifications.
     */
    @Transactional(readOnly = true)
    public List<Reminder> getRecentNotifications(Duration window) {
        return repository.findByUserIdAndNotifiedTrueAndNotifiedAtAfterOrderByNotifiedAtDesc(
                currentUser.currentUserId(), clock.instant().minus(window));
    }

    public void deleteReminder(UUID id) {
        Reminder reminder = repository.findByIdAndUserId(id, currentUser.currentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Reminder", id));
        repository.delete(reminder);
    }

    /**
     * Claims due reminders with row locks, delivers them and marks them notified only after successful delivery.
     * Reminders whose delivery fails stay un-notified and are retried on the next run.
     */
    public int processDueReminders() {
        List<Reminder> due = repository.claimDueReminders(clock.instant(), CLAIM_BATCH_SIZE);
        int delivered = 0;
        for (Reminder reminder : due) {
            if (deliver(reminder)) {
                reminder.setNotified(true);
                reminder.setNotifiedAt(clock.instant());
                repository.save(reminder);
                delivered++;
            }
        }
        return delivered;
    }

    private boolean deliver(Reminder reminder) {
        try {
            for (NotificationChannel channel : channels) {
                channel.send(reminder);
            }
            return true;
        } catch (RuntimeException ex) {
            log.warn("Failed to deliver reminder {}; will retry", reminder.getId(), ex);
            return false;
        }
    }
}
