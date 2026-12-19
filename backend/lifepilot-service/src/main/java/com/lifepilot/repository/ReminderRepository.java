package com.lifepilot.repository;

import com.lifepilot.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import org.springframework.data.domain.Limit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    Optional<Reminder> findByIdAndUserId(UUID id, UUID userId);

    List<Reminder> findByUserIdOrderByReminderTimeAsc(UUID userId);

    List<Reminder> findByUserIdAndNotifiedFalseOrderByReminderTimeAsc(UUID userId);

    List<Reminder> findByUserIdAndNotifiedTrueAndNotifiedAtAfterOrderByNotifiedAtDesc(UUID userId, Instant since);

    List<Reminder> findByUserIdOrderByCreatedAtDesc(UUID userId, Limit limit);

    boolean existsByUserIdAndTitleIgnoreCaseAndReminderTime(UUID userId, String title, Instant reminderTime);

    /**
     * Locks due reminders so that several application instances never deliver the same reminder twice.
     */
    @Query(value = """
            SELECT * FROM reminders
            WHERE notified = FALSE AND reminder_time <= :now
            ORDER BY reminder_time
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Reminder> claimDueReminders(@Param("now") Instant now, @Param("batchSize") int batchSize);
}
