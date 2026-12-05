package com.example.task_flow.service;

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

import java.util.Collections;
import java.util.List;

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


}
