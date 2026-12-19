package com.lifepilot.controller;

import com.lifepilot.dto.TaskRequest;
import com.lifepilot.dto.TaskResponse;
import com.lifepilot.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks")
@Tag(name = "Tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @Operation(summary = "Create a task (returns 200 with the existing task if it is a duplicate)")
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody TaskRequest request) {
        TaskService.TaskCreation result = taskService.createTask(
                request.title(), request.description(), request.dueDate());
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(TaskResponse.from(result.task()));
    }

    @GetMapping
    @Operation(summary = "List all tasks")
    public List<TaskResponse> all() {
        return taskService.getAllTasks().stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/pending")
    @Operation(summary = "List open (pending or in-progress) tasks")
    public List<TaskResponse> pending() {
        return taskService.getPendingTasks().stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/due")
    @Operation(summary = "List open tasks due within a date range")
    public List<TaskResponse> dueBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return taskService.getOpenTasksDueBetween(start, end).stream().map(TaskResponse::from).toList();
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable UUID id) {
        return TaskResponse.from(taskService.getTask(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a task")
    public TaskResponse update(@PathVariable UUID id, @Valid @RequestBody TaskRequest request) {
        return TaskResponse.from(taskService.updateTask(id, request));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Mark a task as completed")
    public TaskResponse complete(@PathVariable UUID id) {
        return TaskResponse.from(taskService.completeTask(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        taskService.deleteTask(id);
    }
}
