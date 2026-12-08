package com.example.task_flow.tasks.service;

import com.example.task_flow.tasks.dto.TaskPatchStatusRequest;
import com.example.task_flow.tasks.dto.TaskPostRequest;
import com.example.task_flow.tasks.dto.TaskPutRequest;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.exception.TaskNotFoundException;
import com.example.task_flow.tasks.mapper.TaskMapper;
import com.example.task_flow.tasks.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repository;
    private final TaskMapper mapper;

    public TaskService(
            TaskRepository repository,
            TaskMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // GET
    public List<TaskResponse> getAllTasks() {
        List<TaskEntity> entities = repository.findAll();

        return entities.stream().map(mapper::map).toList();
    }

    public TaskResponse getTaskById(Long id) {
        TaskEntity entity = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        return mapper.map(entity);
    }

    // POST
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

    // PUT
    @Transactional
    public TaskResponse editTask(Long id, TaskPutRequest request) {
        TaskEntity entity = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        entity.setTitle(request.title());
        entity.setDescription(request.description());
        if (request.status() != null) {
            entity.setStatus(request.status());
        } else {
            entity.setStatus(TaskStatus.TODO);
        }
        if (request.priority() != null) {
            entity.setPriority(request.priority());
        } else {
            entity.setPriority(TaskPriority.MEDIUM);
        }
        entity.setDeadline(request.deadline());
        entity.setUpdatedAt(Instant.now());

        return mapper.map(entity);
    }

    // PATCH
    @Transactional
    public TaskResponse changeStatus(Long id, TaskPatchStatusRequest request) {
        TaskEntity entity = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        entity.setStatus(request.status());

        return mapper.map(entity);
    }

    // DELETE
    @Transactional
    public void deleteTask(Long id) {
        TaskEntity entity = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        repository.delete(entity);
    }
}