package com.example.task_flow.service;

import com.example.task_flow.pages.PageResponse;
import com.example.task_flow.projects.dto.ProjectPostRequest;
import com.example.task_flow.projects.dto.ProjectPutRequest;
import com.example.task_flow.projects.dto.ProjectResponse;
import com.example.task_flow.projects.entity.ProjectEntity;
import com.example.task_flow.projects.exception.ProjectNotEmptyException;
import com.example.task_flow.projects.exception.ProjectNotFoundException;
import com.example.task_flow.projects.mapper.ProjectMapper;
import com.example.task_flow.projects.repository.ProjectRepository;
import com.example.task_flow.projects.service.ProjectService;
import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.mapper.TaskMapper;
import com.example.task_flow.tasks.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTests {

    private final ProjectEntity project = new ProjectEntity(7L, "Release", "Version 1");
    private final PageRequest pageable = PageRequest.of(1, 2);
    private final ProjectRepository projects;
    private final TaskRepository tasks;
    private final ProjectService service;

    ProjectServiceTests(@Mock ProjectRepository projects, @Mock TaskRepository tasks) {
        this.projects = projects;
        this.tasks = tasks;
        service = new ProjectService(projects, tasks, new ProjectMapper(), new TaskMapper());
    }

    @Test
    void shouldReturnEmptyPage() {
        when(projects.findAll(pageable)).thenReturn(Page.empty(pageable));

        assertThat(service.getAllProjects(pageable))
                .isEqualTo(new PageResponse<>(List.of(), 1, 2, 0, 0L));
    }

    @Test
    void shouldPreservePaginationWhenMappingProjects() {
        when(projects.findAll(pageable)).thenReturn(new PageImpl<>(List.of(project), pageable, 3));
        ProjectResponse response = new ProjectResponse(7L, "Release", "Version 1",
                project.getCreatedAt(), project.getUpdatedAt());

        assertThat(service.getAllProjects(pageable))
                .isEqualTo(new PageResponse<>(List.of(response), 1, 2, 2, 3L));
    }

    @Test
    void shouldReturnProjectById() {
        when(projects.findById(7L)).thenReturn(Optional.of(project));

        assertThat(service.getProjectById(7L))
                .isEqualTo(new ProjectResponse(7L, "Release", "Version 1",
                        project.getCreatedAt(), project.getUpdatedAt()));
    }

    @Test
    void shouldReturnTasksWithProjectId() {
        TaskEntity task = new TaskEntity(9L, "Build", null, TaskStatus.TODO, TaskPriority.HIGH, null, project);
        when(projects.existsById(7L)).thenReturn(true);
        when(tasks.findAllByProject_Id(pageable, 7L)).thenReturn(new PageImpl<>(List.of(task), pageable, 3));

        var result = service.getTasksByProjectId(pageable, 7L);

        assertThat(result.totalItems()).isEqualTo(3);
        assertThat(result.content()).singleElement().satisfies(response -> {
            assertThat(response.id()).isEqualTo(9L);
            assertThat(response.projectId()).isEqualTo(7L);
        });
    }

    @Test
    void shouldRejectTaskLookupForMissingProject() {
        when(projects.existsById(7L)).thenReturn(false);

        assertThatThrownBy(() -> service.getTasksByProjectId(pageable, 7L))
                .isInstanceOf(ProjectNotFoundException.class);
        verifyNoInteractions(tasks);
    }

    @Test
    void shouldReturnSavedProjectWhenCreating() {
        when(projects.save(any(ProjectEntity.class))).thenReturn(project);

        var result = service.createNewProject(new ProjectPostRequest("Release", "Version 1"));

        verify(projects).save(assertArg(entity -> {
            assertThat(entity.getId()).isNull();
            assertThat(entity.getName()).isEqualTo("Release");
            assertThat(entity.getDescription()).isEqualTo("Version 1");
        }));
        assertThat(result.id()).isEqualTo(7L);
    }

    @Test
    void shouldRenameProjectAndClearDescription() {
        project.setUpdatedAt(Instant.EPOCH);
        when(projects.findById(7L)).thenReturn(Optional.of(project));
        when(projects.save(project)).thenReturn(project);

        var result = service.editProject(7L, new ProjectPutRequest("Launch", null));

        assertThat(result.name()).isEqualTo("Launch");
        assertThat(result.description()).isNull();
        assertThat(result.updatedAt()).isAfter(Instant.EPOCH);
        assertThat(result.createdAt()).isEqualTo(project.getCreatedAt());
    }

    @Test
    void shouldDeleteEmptyProject() {
        when(projects.findById(7L)).thenReturn(Optional.of(project));
        when(tasks.existsByProject_Id(7L)).thenReturn(false);

        service.deleteProject(7L);

        verify(projects).delete(project);
    }

    @Test
    void shouldRejectDeletionOfNonEmptyProject() {
        when(projects.findById(7L)).thenReturn(Optional.of(project));
        when(tasks.existsByProject_Id(7L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteProject(7L)).isInstanceOf(ProjectNotEmptyException.class);
        verify(projects, never()).delete(any());
    }

    @Test
    void shouldRejectDeletionOfMissingProject() {
        when(projects.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteProject(7L)).isInstanceOf(ProjectNotFoundException.class);
        verifyNoInteractions(tasks);
        verify(projects, never()).delete(any());
    }
}
