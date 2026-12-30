package com.example.task_flow.integration;

import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.repository.TaskRepository;
import com.example.task_flow.testconfig.PostgresTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTest.class)
@WithMockUser
class IntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository repository;

    @Autowired
    private ObjectMapper mapper;

    private Long taskId;

    @AfterEach
    void cleanUp() {
        if (taskId != null) {
            repository.deleteById(taskId);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"PUT", "PATCH"})
    void invalidTransitionRollsBackAllChanges(String method) throws Exception {
        taskId = repository.save(new TaskEntity(null, "Original", null, TaskStatus.TODO,
                TaskPriority.LOW, null, null)).getId();

        var request = method.equals("PUT")
                ? put("/api/v1/tasks/{id}", taskId)
                    .content("""
                            {"title":"Edited","status":"DONE","priority":"HIGH"}
                            """)
                : patch("/api/v1/tasks/{id}/status", taskId).content("""
                            {"status":"DONE"}
                            """);
        mockMvc.perform(request.contentType("application/json"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_TASK_STATUS"));

        var saved = repository.findById(taskId).orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("Original");
        assertThat(saved.getStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void persistsEditsAndStatusChangesAcrossRequests() throws Exception {
        taskId = repository.save(new TaskEntity(null, "Original", null, TaskStatus.TODO,
                TaskPriority.LOW, null, null)).getId();
        mockMvc.perform(put("/api/v1/tasks/{id}", taskId).contentType("application/json")
                        .content("""
                                {"title":"Edited","status":"IN_PROGRESS","priority":"HIGH"}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/v1/tasks/{id}/status", taskId).contentType("application/json")
                        .content("""
                                {"status":"DONE"}
                                """))
                .andExpect(status().isOk());
        var saved = repository.findById(taskId).orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("Edited");
        assertThat(saved.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(saved.getPriority()).isEqualTo(TaskPriority.HIGH);
    }

    @Test
    public void shouldCreateTaskAndSaveItToDatabase() throws Exception {
        Instant deadline = Instant.now()
                .plus(30, ChronoUnit.DAYS)
                .truncatedTo(ChronoUnit.SECONDS);

        String request = """
                {
                    "title": "Write integration test",
                    "description": "Check if it is valid",
                    "status": "IN_PROGRESS",
                    "priority": "HIGH",
                    "deadline": "%s",
                    "projectId": null
                }
                """.formatted(deadline);

        var response = mockMvc.perform(post("/api/v1/tasks")
                        .contentType("application/json")
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Write integration test"))
                .andExpect(jsonPath("$.description").value("Check if it is valid"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.deadline").value(deadline.toString()))
                .andReturn().getResponse();

        taskId = mapper.readTree(response.getContentAsByteArray()).get("id").asLong();
        TaskEntity task = repository.findById(taskId).orElseThrow();
        assertThat(task.getTitle()).isEqualTo("Write integration test");
        assertThat(task.getDescription()).isEqualTo("Check if it is valid");
        assertThat(task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
        assertThat(task.getPriority()).isEqualTo(TaskPriority.HIGH);
        assertThat(task.getDeadline()).isEqualTo(deadline);
    }
}
