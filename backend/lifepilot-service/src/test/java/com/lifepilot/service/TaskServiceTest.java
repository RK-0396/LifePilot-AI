package com.lifepilot.service;

import com.lifepilot.entity.Task;
import com.lifepilot.entity.TaskStatus;
import com.lifepilot.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TaskServiceTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-19T10:00:00Z"), ZoneId.of("UTC"));

    @Mock
    private TaskRepository repository;
    @Mock
    private CurrentUserService currentUser;

    private TaskService service;

    @BeforeEach
    void setUp() {
        when(currentUser.currentUserId()).thenReturn(USER_ID);
        service = new TaskService(repository, currentUser, CLOCK);
    }

    @Test
    void createsPendingTaskOwnedByCurrentUser() {
        when(repository.findByUserIdAndStatusInAndTitleContainingIgnoreCase(eq(USER_ID), any(), anyString()))
                .thenReturn(List.of());
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TaskService.TaskCreation result = service.createTask("  Prepare API docs ", null, LocalDate.of(2026, 12, 20));

        assertThat(result.created()).isTrue();
        assertThat(result.task().getUserId()).isEqualTo(USER_ID);
        assertThat(result.task().getTitle()).isEqualTo("Prepare API docs");
        assertThat(result.task().getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(result.task().getCreatedAt()).isEqualTo(CLOCK.instant());
    }

    @Test
    void doesNotCreateDuplicateOpenTask() {
        Task existing = task("Prepare API docs", LocalDate.of(2026, 12, 20));
        when(repository.findByUserIdAndStatusInAndTitleContainingIgnoreCase(eq(USER_ID), any(), anyString()))
                .thenReturn(List.of(existing));

        TaskService.TaskCreation result = service.createTask("prepare api docs", null, LocalDate.of(2026, 12, 20));

        assertThat(result.created()).isFalse();
        assertThat(result.task()).isSameAs(existing);
        verify(repository, never()).save(any());
    }

    @Test
    void sameTitleWithDifferentDueDateIsNotADuplicate() {
        when(repository.findByUserIdAndStatusInAndTitleContainingIgnoreCase(eq(USER_ID), any(), anyString()))
                .thenReturn(List.of(task("Gym", LocalDate.of(2026, 12, 20))));
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(service.createTask("Gym", null, LocalDate.of(2026, 12, 21)).created()).isTrue();
    }

    @Test
    void rejectsBlankTitle() {
        assertThatThrownBy(() -> service.createTask(" ", null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void completeTaskSetsStatusAndTimestamp() {
        Task task = task("Gym", null);
        when(repository.findByIdAndUserId(task.getId(), USER_ID)).thenReturn(Optional.of(task));
        when(repository.save(task)).thenReturn(task);

        Task completed = service.completeTask(task.getId());

        assertThat(completed.getStatus()).isEqualTo(TaskStatus.COMPLETED);
        assertThat(completed.getCompletedAt()).isEqualTo(CLOCK.instant());
    }

    private static Task task(String title, LocalDate dueDate) {
        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setUserId(USER_ID);
        task.setTitle(title);
        task.setDueDate(dueDate);
        task.setStatus(TaskStatus.PENDING);
        return task;
    }
}
