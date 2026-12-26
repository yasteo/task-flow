package com.example.task_flow.controller;

import com.example.task_flow.pages.PageResponse;
import com.example.task_flow.tasks.controller.TaskController;
import com.example.task_flow.tasks.dto.TaskPatchStatusRequest;
import com.example.task_flow.tasks.dto.TaskPostRequest;
import com.example.task_flow.tasks.dto.TaskPutRequest;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.exception.TaskNotFoundException;
import com.example.task_flow.tasks.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
public class TaskControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private TaskService service;

    @Test
    void shouldReturn200WhenGetAllTasks() throws Exception {
        PageRequest pageRequest = PageRequest.of(0, 10, Sort.by("id").ascending());

        PageResponse<TaskResponse> response = new PageResponse<>(
                Collections.emptyList(),
                0,
                10,
                0,
                0L
        );

        when(service.getAllTasks(pageRequest))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isOk());

        verify(service).getAllTasks(pageRequest);
    }

    @Test
    void shouldReturn200WhenGetTaskById() throws Exception {
        TaskResponse task = new TaskResponse(
                1L,
                "Test controller",
                null,
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                null,
                Instant.now(),
                Instant.now(),
                null
        );

        when (service.getTaskById(1L)).thenReturn(task);

        mockMvc.perform(get("/api/v1/tasks/1"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenGetTaskById() throws Exception {
        final Long id = 404L;

        when(service.getTaskById(id)).thenThrow(new TaskNotFoundException(id));

        mockMvc.perform(get("/api/v1/tasks/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn201WhenCreateNewTask() throws Exception {
        TaskPostRequest request = new TaskPostRequest(
                "Tesk controller",
                "Post request",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                Instant.parse("2026-12-31T23:59:59.00Z"),
                null
        );

        TaskResponse response = new TaskResponse(
                1L,
                "Tesk controller",
                "Post request",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                Instant.parse("2026-12-31T23:59:59.00Z"),
                Instant.now(),
                Instant.now(),
                null
        );

        when(service.createNewTask(request)).thenReturn(response);

        mockMvc.perform(post("/api/v1/tasks")
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(request))
                ).andExpect(status().isCreated());
    }

    @Test
    void shouldReturn400WhenCreateNewTask() throws Exception {
        TaskPostRequest request = new TaskPostRequest(
                "",
                "Post request",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                Instant.parse("2026-12-31T23:59:59.00Z"),
                null
        );

        mockMvc.perform(post("/api/v1/tasks")
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(request))
                ).andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn200WhenEditTask() throws Exception {
        final Long id = 1L;

        final TaskPutRequest request = new TaskPutRequest(
                "Test put request",
                null,
                TaskStatus.TODO,
                TaskPriority.LOW,
                null
        );

        when(service.editTask(id, request))
                .thenReturn(null);

        mockMvc.perform(put("/api/v1/tasks/{id}", id)
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(request))
                ).andExpect(status().isOk());
    }

    @Test
    void shouldReturn400WhenEditTask() throws Exception {
        final Long id = 404L;

        TaskPutRequest request = new TaskPutRequest(
                "",
                null,
                TaskStatus.TODO,
                TaskPriority.LOW,
                null
        );

        mockMvc.perform(put("/api/v1/tasks/{id}", id)
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(request))
                ).andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenEditTask() throws Exception {
        Long id = 404L;

        final TaskPutRequest request = new TaskPutRequest(
                "Task put request",
                null,
                TaskStatus.DONE,
                TaskPriority.HIGH,
                null
        );

        doThrow(new TaskNotFoundException(id))
                .when(service)
                .editTask(id, request);

        mockMvc.perform(put("/api/v1/tasks/{id}", id)
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(request))
                ).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn200WhenChangeStatus() throws Exception {
        Long id = 1L;

        TaskPatchStatusRequest request = new TaskPatchStatusRequest(
                TaskStatus.IN_PROGRESS
        );

        when(service.changeStatus(id, request))
                .thenReturn(null);

        mockMvc.perform(patch("/api/v1/tasks/{id}/status", id)
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(request))
                ).andExpect(status().isOk());
    }

    @Test
    void shouldReturn404WhenChangeStatus() throws Exception {
        Long id = 404L;

        final TaskPatchStatusRequest request = new TaskPatchStatusRequest(
                TaskStatus.DONE
        );

        when(service.changeStatus(id, request))
                .thenThrow(new TaskNotFoundException(id));

        mockMvc.perform(patch("/api/v1/tasks/{id}/status", id)
                        .contentType("application/json")
                        .content(mapper.writeValueAsString(request))
                ).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn204WhenDeleteTask() throws Exception {
        mockMvc.perform(delete("/api/v1/tasks/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeleteTask() throws Exception {
        Long id = 404L;

        doThrow(new TaskNotFoundException(id))
                .when(service)
                .deleteTask(id);

        mockMvc.perform(delete("/api/v1/tasks/{id}", 404L))
                .andExpect(status().isNotFound());
    }
}
