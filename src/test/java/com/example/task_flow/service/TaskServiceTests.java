package com.example.task_flow.service;

import com.example.task_flow.tasks.dto.TaskPostRequest;
import com.example.task_flow.tasks.dto.TaskPutRequest;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.mapper.TaskMapper;
import com.example.task_flow.tasks.repository.TaskRepository;
import com.example.task_flow.tasks.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTests {

    @Mock
    TaskRepository repository;

    @Mock
    TaskMapper mapper;

    @InjectMocks
    TaskService service;

    @Test
    void shouldReturnEmptyListWhenGetAllTasks() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<TaskResponse> tasks = service.getAllTasks();

        assertThat(tasks).isEmpty();
    }

    @Test
    void shouldReturnNotEmptyListWhenGetAllTasks() {
        TaskEntity entity = new TaskEntity(
                1L,
                "Test service",
                "Write Unit tests",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null
        );

        TaskResponse task = new TaskResponse(
                1L,
                "Test service",
                "Write Unit tests",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );

        when(repository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity)).thenReturn(task);

        List<TaskResponse> tasks = service.getAllTasks();

        assertThat(tasks).isNotEmpty();
        assertThat(tasks.getFirst()).isNotNull();
        assertThat(tasks.getFirst()).isInstanceOf(TaskResponse.class);
    }

    @Test
    void shouldReturnValidTaskResponseWhenCreateNewTask() {
        TaskPostRequest request = new TaskPostRequest(
                "Test post request",
                "Hello, world!",
                null,
                null,
                null
        );

        TaskEntity entity = new TaskEntity(
                null,
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null
        );

        TaskEntity saved = new TaskEntity(
                1L,
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null
        );

        TaskResponse response = new TaskResponse(
                1L,
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null,
                saved.getCreatedAt(),
                saved.getUpdatedAt()
        );

        when(mapper.map(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.map(saved)).thenReturn(response);

        TaskResponse actual = service.createNewTask(request);

        assertThat(actual).isEqualTo(response);
    }

    @Test
    void shouldReturnValidTaskResponseWhenEditTask() {
        TaskPutRequest request = new TaskPutRequest(
                "Hello",
                "World",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                null
        );

        Long id = 1L;

        TaskEntity entity = new TaskEntity(
                id,
                "Hello",
                "World",
                TaskStatus.TODO,
                TaskPriority.LOW,
                null
        );

        Optional<TaskEntity> opt = Optional.of(entity);

        TaskResponse response = new TaskResponse(
                id,
                "Hello",
                "World",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                null,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );

        when(repository.findById(id)).thenReturn(opt);
        when(mapper.map(entity)).thenReturn(response);

        TaskResponse actual = service.editTask(id, request);

        assertThat(actual).isEqualTo(response);
    }
}