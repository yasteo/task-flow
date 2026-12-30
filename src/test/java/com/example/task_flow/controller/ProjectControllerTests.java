package com.example.task_flow.controller;

import com.example.task_flow.common.pagination.PageResponse;
import com.example.task_flow.projects.controller.ProjectController;
import com.example.task_flow.projects.dto.ProjectPostRequest;
import com.example.task_flow.projects.dto.ProjectPutRequest;
import com.example.task_flow.projects.dto.ProjectResponse;
import com.example.task_flow.projects.exception.ProjectNotEmptyException;
import com.example.task_flow.projects.exception.ProjectNotFoundException;
import com.example.task_flow.projects.service.ProjectService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.task_flow.security.config.SecurityConfig;
import com.example.task_flow.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(SecurityConfig.class)
@MockitoBean(types = UserRepository.class)
@WebMvcTest(ProjectController.class)
@WithMockUser
class ProjectControllerTests {

    private static final String URL = "/api/v1/projects";
    private final ProjectResponse project = new ProjectResponse(7L, "Launch", null, Instant.EPOCH, Instant.EPOCH);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private ProjectService service;

    @Test
    @WithAnonymousUser
    void shouldRequireAuthenticationForProjects() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    @WithAnonymousUser
    void shouldRejectAnonymousDelete() throws Exception {
        mockMvc.perform(delete(URL + "/7")).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void shouldListProjectsWithDefaultPagination() throws Exception {
        when(service.getAllProjects(PageRequest.of(0, 10, Sort.by("id"))))
                .thenReturn(new PageResponse<>(List.of(project), 0, 10, 1, 1L));

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Launch"))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void shouldReturnProjectById() throws Exception {
        when(service.getProjectById(7L)).thenReturn(project);

        mockMvc.perform(get(URL + "/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void shouldReturn404ForMissingProject() throws Exception {
        when(service.getProjectById(7L)).thenThrow(new ProjectNotFoundException(7L));

        mockMvc.perform(get(URL + "/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PROJECT_NOT_FOUND"));
    }

    @Test
    void shouldPassPaginationToProjectTasks() throws Exception {
        when(service.getTasksByProjectId(PageRequest.of(1, 5, Sort.by("id")), 7L))
                .thenReturn(new PageResponse<>(List.of(), 1, 5, 0, 0L));

        mockMvc.perform(get(URL + "/7/tasks?page=1&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentPage").value(1))
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void shouldReturn404ForTasksOfMissingProject() throws Exception {
        when(service.getTasksByProjectId(any(), eq(7L))).thenThrow(new ProjectNotFoundException(7L));

        mockMvc.perform(get(URL + "/7/tasks")).andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateProjectAndReturnLocation() throws Exception {
        var request = new ProjectPostRequest("Launch", null);
        when(service.createNewProject(request)).thenReturn(project);

        mockMvc.perform(post(URL).contentType(APPLICATION_JSON).content(mapper.writeValueAsBytes(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", URL + "/7"))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void shouldRejectBlankName() throws Exception {
        var request = new ProjectPostRequest(" ", null);

        mockMvc.perform(post(URL).contentType(APPLICATION_JSON).content(mapper.writeValueAsBytes(request)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void shouldUpdateProject() throws Exception {
        var request = new ProjectPutRequest("Launch", null);
        when(service.editProject(7L, request)).thenReturn(project);

        mockMvc.perform(put(URL + "/7").contentType(APPLICATION_JSON).content(mapper.writeValueAsBytes(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Launch"));
    }

    @Test
    void shouldRejectTooLongDescription() throws Exception {
        var request = new ProjectPutRequest("Launch", "a".repeat(1025));

        mockMvc.perform(put(URL + "/7").contentType(APPLICATION_JSON).content(mapper.writeValueAsBytes(request)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void shouldReturn404WhenUpdatingMissingProject() throws Exception {
        var request = new ProjectPutRequest("Launch", null);
        when(service.editProject(7L, request)).thenThrow(new ProjectNotFoundException(7L));

        mockMvc.perform(put(URL + "/7").contentType(APPLICATION_JSON).content(mapper.writeValueAsBytes(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteProject() throws Exception {
        mockMvc.perform(delete(URL + "/7")).andExpect(status().isNoContent());
        verify(service).deleteProject(7L);
    }

    @Test
    void shouldReturn404WhenDeletingMissingProject() throws Exception {
        doThrow(new ProjectNotFoundException(7L)).when(service).deleteProject(7L);

        mockMvc.perform(delete(URL + "/7")).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnConflictWhenDeletingNonEmptyProject() throws Exception {
        doThrow(new ProjectNotEmptyException(7L)).when(service).deleteProject(7L);

        mockMvc.perform(delete(URL + "/7"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("PROJECT_NOT_EMPTY"));
    }
}
