package com.example.task_flow.integration;

import com.example.task_flow.projects.dto.ProjectPostRequest;
import com.example.task_flow.projects.dto.ProjectResponse;
import com.example.task_flow.projects.repository.ProjectRepository;
import com.example.task_flow.testconfig.PostgresTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTest.class)
@Transactional
@WithMockUser
class ProjectIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProjectRepository projects;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void shouldCreateProjectAndSaveItToDatabase() throws Exception {
        var request = new ProjectPostRequest("Release", "Version 1");

        var response = mockMvc.perform(post("/api/v1/projects")
                        .contentType(APPLICATION_JSON)
                        .content(mapper.writeValueAsBytes(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(request.name()))
                .andExpect(jsonPath("$.description").value(request.description()))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.updatedAt").isNotEmpty())
                .andReturn().getResponse();

        var created = mapper.readValue(response.getContentAsByteArray(), ProjectResponse.class);
        assertThat(response.getHeader("Location")).isEqualTo("/api/v1/projects/" + created.id());

        var saved = projects.findById(created.id()).orElseThrow();
        assertThat(saved.getName()).isEqualTo(request.name());
        assertThat(saved.getDescription()).isEqualTo(request.description());
    }
}
