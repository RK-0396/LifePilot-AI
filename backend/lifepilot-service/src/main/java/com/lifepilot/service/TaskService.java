package com.lifepilot.service;

import com.lifepilot.dto.TaskRequest;
import com.lifepilot.entity.Task;
import com.lifepilot.entity.TaskStatus;
import com.lifepilot.exception.ResourceNotFoundException;
import com.lifepilot.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class TaskService {

    public static final List<TaskStatus> OPEN_STATUSES = List.of(TaskStatus.PENDING, TaskStatus.IN_PROGRESS);

    private final TaskRepository repository;
    private final CurrentUserService currentUser;
    private final Clock clock;

    public TaskService(TaskRepository repository, CurrentUserService currentUser, Clock clock) {
        this.repository = repository;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    /**
     * Creates a task unless an open task with the same title and due date already exists.
     */
    public TaskCreation createTask(String title, String description, LocalDate dueDate) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Task title is required");
        }
        String trimmedTitle = title.trim();
        UUID userId = currentUser.currentUserId();

        Optional<Task> duplicate = repository
                .findByUserIdAndStatusInAndTitleContainingIgnoreCase(userId, OPEN_STATUSES, trimmedTitle)
                .stream()
                .filter(task -> task.getTitle().equalsIgnoreCase(trimmedTitle))
                .filter(task -> Objects.equals(task.getDueDate(), dueDate))
                .findFirst();
        if (duplicate.isPresent()) {
            return new TaskCreation(duplicate.get(), false);
        }

        Task task = new Task();
        task.setUserId(userId);
        task.setTitle(trimmedTitle);
        task.setDescription(description);
        task.setDueDate(dueDate);
        task.setStatus(TaskStatus.PENDING);
        task.setCreatedAt(clock.instant());
        return new TaskCreation(repository.save(task), true);
    }

    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return repository.findByUserIdOrderByCreatedAtDesc(currentUser.currentUserId());
    }

    @Transactional(readOnly = true)
    public List<Task> getPendingTasks() {
        return repository.findByUserIdAndStatusInOrderByDueDateAscCreatedAtAsc(
                currentUser.currentUserId(), OPEN_STATUSES);
    }

    @Transactional(readOnly = true)
    public List<Task> getOpenTasksDueBetween(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date must not be before start date");
        }
        return repository.findByUserIdAndStatusInAndDueDateBetweenOrderByDueDateAsc(
                currentUser.currentUserId(), OPEN_STATUSES, start, end);
    }

    @Transactional(readOnly = true)
    public List<Task> findTasksByTitle(String titleFragment) {
        return repository.findByUserIdAndTitleContainingIgnoreCase(currentUser.currentUserId(), titleFragment.trim());
    }

    public List<Task> findOpenTasksByTitle(String titleFragment) {
        return repository.findByUserIdAndStatusInAndTitleContainingIgnoreCase(
                currentUser.currentUserId(), OPEN_STATUSES, titleFragment.trim());
    }

    @Transactional(readOnly = true)
    public Task getTask(UUID id) {
        return repository.findByIdAndUserId(id, currentUser.currentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    public Task updateTask(UUID id, TaskRequest request) {
        Task task = getTask(id);
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());
        if (request.status() != null) {
            applyStatus(task, request.status());
        }
        return repository.save(task);
    }

    public Task completeTask(UUID id) {
        Task task = getTask(id);
        applyStatus(task, TaskStatus.COMPLETED);
        return repository.save(task);
    }

    public void deleteTask(UUID id) {
        repository.delete(getTask(id));
    }

    private void applyStatus(Task task, TaskStatus status) {
        if (status != TaskStatus.COMPLETED) {
            task.setCompletedAt(null);
        } else if (task.getStatus() != TaskStatus.COMPLETED || task.getCompletedAt() == null) {
            task.setCompletedAt(clock.instant());
        }
        task.setStatus(status);
    }

    public record TaskCreation(Task task, boolean created) {
    }
}
