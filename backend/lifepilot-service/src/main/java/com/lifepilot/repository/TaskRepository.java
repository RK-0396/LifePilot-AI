package com.lifepilot.repository;

import com.lifepilot.entity.Task;
import com.lifepilot.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import org.springframework.data.domain.Limit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    Optional<Task> findByIdAndUserId(UUID id, UUID userId);

    List<Task> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<Task> findByUserIdAndStatusInOrderByDueDateAscCreatedAtAsc(UUID userId, Collection<TaskStatus> statuses);

    List<Task> findByUserIdAndStatusInAndDueDateBetweenOrderByDueDateAsc(
            UUID userId, Collection<TaskStatus> statuses, LocalDate start, LocalDate end);

    List<Task> findByUserIdAndStatusInAndTitleContainingIgnoreCase(
            UUID userId, Collection<TaskStatus> statuses, String title);

    List<Task> findByUserIdAndTitleContainingIgnoreCase(UUID userId, String title);

    List<Task> findByUserIdOrderByCreatedAtDesc(UUID userId, Limit limit);
}
