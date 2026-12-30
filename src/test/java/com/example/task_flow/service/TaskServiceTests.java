package com.example.task_flow.service;

import com.example.task_flow.common.pagination.PageResponse;
import com.example.task_flow.projects.entity.ProjectEntity;
import com.example.task_flow.projects.exception.ProjectNotFoundException;
import com.example.task_flow.projects.service.ProjectService;
import com.example.task_flow.tasks.dto.*;
import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.exception.TaskNotFoundException;
import com.example.task_flow.tasks.mapper.TaskMapper;
import com.example.task_flow.tasks.repository.TaskRepository;
import com.example.task_flow.tasks.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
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
class TaskServiceTests {
    @Mock TaskRepository repository;
    @Mock ProjectService projects;
    private TaskService service;
    private final PageRequest page = PageRequest.of(1, 2);
    private final ProjectEntity project = new ProjectEntity(7L, "Release", null);
    private final TaskEntity task = new TaskEntity(1L, "Build", "Old", TaskStatus.IN_PROGRESS,
            TaskPriority.LOW, null, project);

    @BeforeEach
    void setUp() {
        service = new TaskService(repository, new TaskMapper(), projects);
    }

    @Test
    void returnsEmptyPage() {
        when(repository.findAll(page)).thenReturn(Page.empty(page));
        assertThat(service.getAllTasks(page)).isEqualTo(new PageResponse<>(List.of(), 1, 2, 0, 0L));
    }

    @Test
    void mapsProjectAndPagination() {
        when(repository.findAll(page)).thenReturn(new PageImpl<>(List.of(task), page, 3));
        var response = new TaskResponse(1L, "Build", "Old", TaskStatus.IN_PROGRESS, TaskPriority.LOW,
                null, task.getCreatedAt(), task.getUpdatedAt(), 7L);
        assertThat(service.getAllTasks(page)).isEqualTo(new PageResponse<>(List.of(response), 1, 2, 2, 3L));
    }

    private TaskPostRequest request(Long projectId) {
        return new TaskPostRequest("Build", null, TaskStatus.TODO, TaskPriority.HIGH, null, projectId);
    }

    @Test
    void createsStandaloneTask() {
        when(repository.save(any(TaskEntity.class))).thenAnswer(call -> {
            TaskEntity entity = call.getArgument(0);
            entity.setId(42L);
            return entity;
        });
        var result = service.createNewTask(request(null));
        assertThat(result.id()).isEqualTo(42L);
        assertThat(result.projectId()).isNull();
        assertThat(result.title()).isEqualTo("Build");
        assertThat(result.status()).isEqualTo(TaskStatus.TODO);
        assertThat(result.priority()).isEqualTo(TaskPriority.HIGH);
        verifyNoInteractions(projects);
    }

    @Test
    void assignsRequestedProjectBeforeSaving() {
        when(projects.getEntityById(7L)).thenReturn(project);
        when(repository.save(any(TaskEntity.class))).thenAnswer(call -> call.getArgument(0));
        assertThat(service.createNewTask(request(7L)).projectId()).isEqualTo(7L);
        verify(repository).save(assertArg(entity -> assertThat(entity.getProject()).isSameAs(project)));
    }

    @Test
    void missingProjectPreventsCreation() {
        when(projects.getEntityById(7L)).thenThrow(new ProjectNotFoundException(7L));
        assertThatThrownBy(() -> service.createNewTask(request(7L))).isInstanceOf(ProjectNotFoundException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void editsManagedTaskPreservingProjectAndCreationTime() {
        task.setUpdatedAt(Instant.EPOCH);
        var created = task.getCreatedAt();
        var deadline = Instant.now().plusSeconds(86400);
        when(repository.findById(1L)).thenReturn(Optional.of(task));

        var result = service.editTask(1L, new TaskPutRequest("Deploy", null, TaskStatus.DONE,
                TaskPriority.HIGH, deadline));

        assertThat(task.getTitle()).isEqualTo("Deploy");
        assertThat(task.getDescription()).isNull();
        assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(task.getUpdatedAt()).isAfter(Instant.EPOCH);
        assertThat(result).isEqualTo(new TaskResponse(1L, "Deploy", null, TaskStatus.DONE,
                TaskPriority.HIGH, deadline, created, task.getUpdatedAt(), 7L));
    }

    @Test
    void patchChangesOnlyStatusAndUpdateTime() {
        task.setUpdatedAt(Instant.EPOCH);
        when(repository.findById(1L)).thenReturn(Optional.of(task));
        var result = service.changeStatus(1L, new TaskPatchStatusRequest(TaskStatus.DONE));
        assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(task.getUpdatedAt()).isAfter(Instant.EPOCH);
        assertThat(result).isEqualTo(new TaskResponse(1L, "Build", "Old", TaskStatus.DONE,
                TaskPriority.LOW, null, task.getCreatedAt(), task.getUpdatedAt(), 7L));
    }

    @Test
    void refusesToDeleteMissingTask() {
        assertThatThrownBy(() -> service.deleteTask(99L)).isInstanceOf(TaskNotFoundException.class);
        verify(repository, never()).delete(any(TaskEntity.class));
    }
}
