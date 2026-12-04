package com.example.task_flow.tasks.service;

import com.example.task_flow.tasks.dto.TaskPostRequest;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.exception.TaskNotFoundException;
import com.example.task_flow.tasks.mapper.TaskMapper;
import com.example.task_flow.tasks.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repository;
    private final TaskMapper mapper;

    private final String notFoundMessage = "Нет задачи с таким ID";

    public TaskService(
            TaskRepository repository,
            TaskMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<TaskResponse> getAllTasks() {
        List<TaskEntity> entities = repository.findAll();

        return entities.stream().map(mapper::map).toList();
    }

    public TaskResponse getTaskById(Long id) {
        TaskEntity entity = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(notFoundMessage));

        return mapper.map(entity);
    }

    public TaskResponse createNewTask(TaskPostRequest request) {
        TaskEntity entity = mapper.map(request);

        if (entity.getStatus() == null) {
            entity.setStatus(TaskStatus.TODO);
        }
        if (entity.getPriority() == null) {
            entity.setPriority(TaskPriority.MEDIUM);
        }

        TaskEntity saved = repository.save(entity);

        return mapper.map(saved);
    }
}
