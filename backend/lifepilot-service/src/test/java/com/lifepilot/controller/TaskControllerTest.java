package com.lifepilot.controller;

import com.lifepilot.entity.Task;
import com.lifepilot.entity.TaskStatus;
import com.lifepilot.exception.ResourceNotFoundException;
import com.lifepilot.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void createReturns201() throws Exception {
        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setTitle("Prepare API docs");
        task.setDueDate(LocalDate.of(2026, 12, 20));
        task.setStatus(TaskStatus.PENDING);
        when(taskService.createTask("Prepare API docs", null, LocalDate.of(2026, 12, 20)))
                .thenReturn(new TaskService.TaskCreation(task, true));

        mvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Prepare API docs\",\"dueDate\":\"2026-12-20\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Prepare API docs"))
                .andExpect(jsonPath("$.dueDate").value("2026-12-20"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void createValidatesTitle() throws Exception {
        mvc.perform(post("/api/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void completeUnknownTaskReturns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(taskService.completeTask(id)).thenThrow(new ResourceNotFoundException("Task", id));

        mvc.perform(patch("/api/v1/tasks/{id}/complete", id))
                .andExpect(status().isNotFound());
    }
}
