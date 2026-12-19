package com.lifepilot.tools;

import com.lifepilot.entity.Task;
import com.lifepilot.entity.TaskStatus;
import com.lifepilot.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskToolsTest {

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskTools tools;

    @Test
    void createTaskParsesIsoDate() {
        Task task = task("Java interview prep");
        when(taskService.createTask("Java interview prep", null, LocalDate.of(2026, 12, 20)))
                .thenReturn(new TaskService.TaskCreation(task, true));

        String result = tools.createTask("Java interview prep", "", "2026-12-20");

        assertThat(result).startsWith("Task created:").contains("Java interview prep");
    }

    @Test
    void createTaskReportsDuplicate() {
        when(taskService.createTask("Gym", null, null))
                .thenReturn(new TaskService.TaskCreation(task("Gym"), false));

        assertThat(tools.createTask("Gym", null, null)).startsWith("Task already exists");
    }

    @Test
    void invalidDateIsReportedToTheModel() {
        assertThatThrownBy(() -> tools.createTask("Gym", null, "tomorrow"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("yyyy-MM-dd");
    }

    @Test
    void completeTaskByUniqueTitle() {
        Task task = task("Java interview prep");
        when(taskService.findOpenTasksByTitle("java")).thenReturn(List.of(task));
        Task completed = task("Java interview prep");
        completed.setStatus(TaskStatus.COMPLETED);
        when(taskService.completeTask(task.getId())).thenReturn(completed);

        assertThat(tools.completeTask("java")).startsWith("Task completed:").contains("COMPLETED");
    }

    @Test
    void completeTaskAsksForClarificationWhenAmbiguous() {
        when(taskService.findOpenTasksByTitle("prep")).thenReturn(List.of(task("Java prep"), task("Spring prep")));

        String result = tools.completeTask("prep");

        assertThat(result).contains("Several open tasks match").contains("Java prep").contains("Spring prep");
        verify(taskService, never()).completeTask(any());
    }

    @Test
    void completeTaskWithNoMatch() {
        when(taskService.findOpenTasksByTitle("unknown")).thenReturn(List.of());

        assertThat(tools.completeTask("unknown")).startsWith("No open task matches");
    }

    private static Task task(String title) {
        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setTitle(title);
        task.setStatus(TaskStatus.PENDING);
        return task;
    }
}
