package com.lifepilot.tools;

import com.lifepilot.dto.TaskRequest;
import com.lifepilot.entity.Task;
import com.lifepilot.entity.TaskStatus;
import com.lifepilot.service.TaskService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Component
public class TaskTools {

    private final TaskService taskService;

    public TaskTools(TaskService taskService) {
        this.taskService = taskService;
    }

    @Tool(description = "Create a personal task. Does not create a duplicate if an open task with the "
            + "same title and due date exists.")
    public String createTask(
            @ToolParam(description = "Short task title") String title,
            @ToolParam(description = "Optional longer description", required = false) String description,
            @ToolParam(description = "Optional due date in yyyy-MM-dd format", required = false) String dueDate) {
        TaskService.TaskCreation result = taskService.createTask(
                title, ToolInputs.isBlank(description) ? null : description, ToolInputs.optionalDate(dueDate));
        return (result.created() ? "Task created: " : "Task already exists, nothing created: ")
                + describe(result.task());
    }

    @Tool(description = "List all open (pending or in-progress) tasks, ordered by due date")
    public String getPendingTasks() {
        return describeAll("Open tasks", taskService.getPendingTasks());
    }

    @Tool(description = "List open tasks due between two dates (inclusive), e.g. for 'this week' or 'today'")
    public String getTasksDueBetween(
            @ToolParam(description = "Start date in yyyy-MM-dd format") String startDate,
            @ToolParam(description = "End date in yyyy-MM-dd format") String endDate) {
        LocalDate start = ToolInputs.date(startDate);
        LocalDate end = ToolInputs.date(endDate);
        return describeAll("Open tasks due " + start + " to " + end, taskService.getOpenTasksDueBetween(start, end));
    }

    @Tool(description = "Mark a task as completed. Pass the task id if known, otherwise a title or part of it. "
            + "If several tasks match, the matches are returned so you can ask the user which one.")
    public String completeTask(
            @ToolParam(description = "Task id (UUID) or title text") String taskIdOrTitle) {
        Task task = resolveSingleTask(taskIdOrTitle, false);
        if (task == null) {
            return ambiguousOrMissing(taskIdOrTitle, false);
        }
        return "Task completed: " + describe(taskService.completeTask(task.getId()));
    }

    @Tool(description = "Update an existing task. Only the provided fields are changed.")
    public String updateTask(
            @ToolParam(description = "Task id (UUID) or title text") String taskIdOrTitle,
            @ToolParam(description = "New title", required = false) String title,
            @ToolParam(description = "New description", required = false) String description,
            @ToolParam(description = "New due date in yyyy-MM-dd format", required = false) String dueDate,
            @ToolParam(description = "New status: PENDING, IN_PROGRESS or COMPLETED", required = false)
            String status) {
        Task task = resolveSingleTask(taskIdOrTitle, true);
        if (task == null) {
            return ambiguousOrMissing(taskIdOrTitle, true);
        }
        TaskRequest request = new TaskRequest(
                ToolInputs.isBlank(title) ? task.getTitle() : title,
                ToolInputs.isBlank(description) ? task.getDescription() : description,
                ToolInputs.isBlank(dueDate) ? task.getDueDate() : ToolInputs.date(dueDate),
                ToolInputs.isBlank(status) ? null : parseStatus(status));
        return "Task updated: " + describe(taskService.updateTask(task.getId(), request));
    }

    private Task resolveSingleTask(String taskIdOrTitle, boolean includeCompleted) {
        if (ToolInputs.isBlank(taskIdOrTitle)) {
            throw new IllegalArgumentException("A task id or title is required");
        }
        if (looksLikeUuid(taskIdOrTitle)) {
            return taskService.getTask(ToolInputs.uuid(taskIdOrTitle));
        }
        List<Task> matches = findByTitle(taskIdOrTitle, includeCompleted);
        return matches.size() == 1 ? matches.getFirst() : null;
    }

    private List<Task> findByTitle(String title, boolean includeCompleted) {
        return includeCompleted ? taskService.findTasksByTitle(title) : taskService.findOpenTasksByTitle(title);
    }

    private String ambiguousOrMissing(String title, boolean includeCompleted) {
        List<Task> matches = findByTitle(title, includeCompleted);
        String kind = includeCompleted ? "task" : "open task";
        if (matches.isEmpty()) {
            return "No " + kind + " matches '" + title + "'. Nothing was changed.";
        }
        return describeAll("Several " + kind + "s match '" + title + "'. Nothing was changed; ask the user which one",
                matches);
    }

    private static TaskStatus parseStatus(String status) {
        try {
            return TaskStatus.valueOf(status.trim().toUpperCase(Locale.ROOT).replace(' ', '_'));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid status '" + status + "'. Use PENDING, IN_PROGRESS or COMPLETED.");
        }
    }

    private static boolean looksLikeUuid(String value) {
        return value.trim().matches("[0-9a-fA-F-]{36}");
    }

    static String describe(Task task) {
        return "[id=" + task.getId() + "] " + task.getTitle()
                + (task.getDueDate() != null ? " (due " + task.getDueDate() + ")" : " (no due date)")
                + " status=" + task.getStatus()
                + (task.getDescription() != null ? " - " + task.getDescription() : "");
    }

    private static String describeAll(String heading, List<Task> tasks) {
        if (tasks.isEmpty()) {
            return heading + ": none found.";
        }
        return heading + " (" + tasks.size() + "):\n"
                + tasks.stream().map(task -> "- " + describe(task)).collect(Collectors.joining("\n"));
    }
}
