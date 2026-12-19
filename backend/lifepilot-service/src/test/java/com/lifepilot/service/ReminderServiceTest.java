package com.lifepilot.service;

import com.lifepilot.config.LifePilotProperties;
import com.lifepilot.entity.Reminder;
import com.lifepilot.notification.NotificationChannel;
import com.lifepilot.repository.ReminderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReminderServiceTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    // 2026-12-19 15:30 in Asia/Kolkata
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-19T10:00:00Z"), ZONE);

    @Mock
    private ReminderRepository repository;
    @Mock
    private CurrentUserService currentUser;
    @Mock
    private NotificationChannel channel;

    private ReminderService service;

    @BeforeEach
    void setUp() {
        LifePilotProperties properties = new LifePilotProperties("Asia/Kolkata", "INR", null, null, null);
        service = new ReminderService(repository, currentUser, List.of(channel), CLOCK, properties);
    }

    @Test
    void storesLocalTimeInConfiguredZoneAsInstant() {
        when(currentUser.currentUserId()).thenReturn(USER_ID);
        when(repository.save(any(Reminder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Reminder reminder = service.createReminder("Call Rahul", LocalDateTime.of(2026, 12, 20, 20, 0));

        assertThat(reminder.getReminderTime()).isEqualTo(Instant.parse("2026-12-20T14:30:00Z"));
        assertThat(reminder.getUserId()).isEqualTo(USER_ID);
        assertThat(reminder.isNotified()).isFalse();
    }

    @Test
    void rejectsReminderInThePast() {
        assertThatThrownBy(() -> service.createReminder("Old", LocalDateTime.of(2026, 12, 19, 9, 0)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("past");
    }

    @Test
    void marksReminderNotifiedOnlyAfterSuccessfulDelivery() {
        Reminder ok = reminder("ok");
        Reminder failing = reminder("failing");
        when(repository.claimDueReminders(any(), anyInt())).thenReturn(List.of(ok, failing));
        doThrow(new IllegalStateException("channel down")).when(channel).send(failing);

        int delivered = service.processDueReminders();

        assertThat(delivered).isEqualTo(1);
        assertThat(ok.isNotified()).isTrue();
        assertThat(ok.getNotifiedAt()).isEqualTo(CLOCK.instant());
        assertThat(failing.isNotified()).isFalse();
        verify(repository).save(ok);
        verify(repository, never()).save(failing);
    }

    private static Reminder reminder(String title) {
        Reminder reminder = new Reminder();
        reminder.setId(UUID.randomUUID());
        reminder.setUserId(USER_ID);
        reminder.setTitle(title);
        reminder.setReminderTime(CLOCK.instant().minusSeconds(60));
        return reminder;
    }
}
