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
        Page<TaskEntity> page = Page.empty();

        PageResponse<TaskResponse> expected = new PageResponse<>(
                Collections.emptyList(),
                0,
                10,
                0,
                0L
        );

        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.map(page)).thenReturn(expected);

        PageResponse<TaskResponse> actual = service.getAllTasks(pageable);

        assertThat(actual).isEqualTo(expected);

        verify(repository).findAll(pageable);
        verify(mapper).map(page);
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
                        deadline

                ),
                new TaskEntity(
                        2L,
                        "Test 2",
                        "Hello again",
                        TaskStatus.DONE,
                        TaskPriority.HIGH,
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
                        entities.getFirst().getUpdatedAt()

                ),
                new TaskResponse(
                        2L,
                        "Test 2",
                        "Hello again",
                        TaskStatus.DONE,
                        TaskPriority.HIGH,
                        null,
                        entities.getLast().getCreatedAt(),
                        entities.getLast().getUpdatedAt()
                )
        );

        Page<TaskEntity> page = new PageImpl<>(entities);

        PageResponse<TaskResponse> expected = new PageResponse<>(
                responses,
                0,
                10,
                1,
                2L
        );

        when(repository.findAll(pageable)).thenReturn(page);
        when(mapper.map(page)).thenReturn(expected);

        PageResponse<TaskResponse> actual = service.getAllTasks(pageable);

        assertThat(actual).isEqualTo(expected);

        verify(repository).findAll(pageable);
        verify(mapper).map(page);
    }

    @Test
    void shouldReturnValidTaskResponseWhenCreateNewTask() {
        TaskPostRequest request = new TaskPostRequest(
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                deadline
        );

        TaskEntity entity = new TaskEntity(
                null,
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                deadline
        );

        TaskEntity saved = new TaskEntity(
                1L,
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                deadline
        );

        TaskResponse expected = new TaskResponse(
                1L,
                "Test post request",
                "Hello, world!",
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                deadline,
                saved.getCreatedAt(),
                saved.getUpdatedAt()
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
                entity.getUpdatedAt()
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
                deadline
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
                entity.getUpdatedAt()
        );

        when(repository.findById(id)).thenReturn(opt);
        when(mapper.map(entity)).thenReturn(expected);

        TaskResponse actual = service.changeStatus(id, request);

        assertThat(actual).isEqualTo(expected);

        verify(repository).findById(id);
        verify(mapper).map(entity);
    }
}