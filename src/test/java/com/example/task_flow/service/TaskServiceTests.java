package com.example.task_flow.service;

import com.example.task_flow.pages.PageResponse;
import com.example.task_flow.tasks.dto.TaskPatchStatusRequest;
import com.example.task_flow.tasks.dto.TaskPostRequest;
import com.example.task_flow.tasks.dto.TaskPutRequest;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.mapper.TaskMapper;
import com.example.task_flow.tasks.repository.TaskRepository;
import com.example.task_flow.tasks.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    private Pageable pageable;

    private Instant deadline;

    @BeforeEach
    void setUp() {
        pageable = PageRequest.of(
                0,
                10,
                Sort.by("id").ascending()
        );

        deadline = Instant.now()
                .plus(30, ChronoUnit.DAYS)
                .truncatedTo(ChronoUnit.SECONDS);
    }

    @Test
    void shouldReturnEmptyListWhenGetAllTasks() {
        Page<TaskEntity> page = Page.empty(pageable);

        PageResponse<TaskResponse> expected = new PageResponse<>(
                Collections.emptyList(),
                0,
                10,
                0,
                0L
        );

        when(repository.findAll(pageable)).thenReturn(page);

        PageResponse<TaskResponse> actual = service.getAllTasks(pageable);

        assertThat(actual).isEqualTo(expected);

        verify(repository).findAll(pageable);
        verifyNoInteractions(mapper);
    }

    @Test
    void shouldReturnNotEmptyListWhenGetAllTasks() {
        List<TaskEntity> entities = List.of(
                new TaskEntity(
                        1L,
                        "Test 1",
                        "Hi there!",
                        TaskStatus.IN_PROGRESS,
                        TaskPriority.MEDIUM,
                        deadline,
                        null
                ),
                new TaskEntity(
                        2L,
                        "Test 2",
                        "Hello again",
                        TaskStatus.DONE,
                        TaskPriority.HIGH,
                        null,
                        null
                )
        );

        List<TaskResponse> responses = List.of(
                new TaskResponse(
                        1L,
                        "Test 1",
                        "Hi there!",
                        TaskStatus.IN_PROGRESS,
                        TaskPriority.MEDIUM,
                        deadline,
                        entities.getFirst().getCreatedAt(),
                        entities.getFirst().getUpdatedAt(),
                        null
                ),
                new TaskResponse(
                        2L,
                        "Test 2",
                        "Hello again",
                        TaskStatus.DONE,
                        TaskPriority.HIGH,
                        null,
                        entities.getLast().getCreatedAt(),
                        entities.getLast().getUpdatedAt(),
                        null
                )
        );

        Page<TaskEntity> page = new PageImpl<>(entities, pageable, entities.size());

        PageResponse<TaskResponse> expected = new PageResponse<>(
                responses,
                0,
                10,
                1,
                2L
        );

        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.map(entities.getFirst())).thenReturn(responses.getFirst());
        when(mapper.map(entities.getLast())).thenReturn(responses.getLast());

        PageResponse<TaskResponse> actual = service.getAllTasks(pageable);

        assertThat(actual).isEqualTo(expected);

        verify(repository).findAll(pageable);
    }

    @Test
    void shouldReturnValidTaskResponseWhenCreateNewTask() {
        TaskPostRequest request = new TaskPostRequest(
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                deadline,
                null
        );

        TaskEntity entity = new TaskEntity(
                null,
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                deadline,
                null
        );

        TaskEntity saved = new TaskEntity(
                1L,
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                deadline,
                null
        );

        TaskResponse expected = new TaskResponse(
                1L,
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                deadline,
                saved.getCreatedAt(),
                saved.getUpdatedAt(),
                null
        );

        when(mapper.map(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(saved);
        when(mapper.map(saved)).thenReturn(expected);

        TaskResponse actual = service.createNewTask(request);

        assertThat(actual).isEqualTo(expected);

        verify(mapper).map(request);
        verify(repository).save(entity);
        verify(mapper).map(saved);
    }

    @Test
    void shouldReturnValidTaskResponseWhenEditTask() {
        TaskPutRequest request = new TaskPutRequest(
                "Text",
                "Swap",
                TaskStatus.DONE,
                TaskPriority.HIGH,
                deadline
        );

        Long id = 1L;

        TaskEntity entity = new TaskEntity(
                id,
                "Something here",
                "And something there",
                TaskStatus.TODO,
                TaskPriority.LOW,
                null,
                null
        );

        Optional<TaskEntity> opt = Optional.of(entity);

        TaskResponse expected = new TaskResponse(
                id,
                "Text",
                "Swap",
                TaskStatus.DONE,
                TaskPriority.HIGH,
                deadline,
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                null
        );

        when(repository.findById(id)).thenReturn(opt);
        when(mapper.map(entity)).thenReturn(expected);

        TaskResponse actual = service.editTask(id, request);

        assertThat(actual).isEqualTo(expected);

        verify(repository).findById(id);
        verify(mapper).map(entity);
    }

    @Test
    void shouldChangeStatusWhenChangeStatus() {
        TaskPatchStatusRequest request = new TaskPatchStatusRequest(
                TaskStatus.IN_PROGRESS
        );

        Long id = 1L;

        TaskEntity entity = new TaskEntity(
                id,
                "Learn Spring Boot",
                "Write pet projects",
                TaskStatus.TODO,
                TaskPriority.HIGH,
                deadline,
                null
        );

        Optional<TaskEntity> opt = Optional.of(entity);

        TaskResponse expected = new TaskResponse(
                id,
                "Learn Spring Boot",
                "Write pet projects",
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                deadline,
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                null
        );

        when(repository.findById(id)).thenReturn(opt);
        when(mapper.map(entity)).thenReturn(expected);

        TaskResponse actual = service.changeStatus(id, request);

        assertThat(actual).isEqualTo(expected);

        verify(repository).findById(id);
        verify(mapper).map(entity);
    }
}