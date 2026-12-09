package com.example.task_flow.tasks.service;

import com.example.task_flow.pages.PageResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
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
    public PageResponse<TaskResponse> getAllTasks(Pageable pageable) {
        Page<TaskEntity> tasks = repository.findAll(pageable);

        return mapper.map(tasks);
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
    @Transactional(readOnly = true)
    public TaskResponse editTask(Long id, TaskPutRequest request) throws TaskNotFoundException {
        TaskEntity entity = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setStatus(request.status());
        entity.setPriority(request.priority());
        entity.setDeadline(request.deadline());
        entity.setUpdatedAt(Instant.now());

        repository.save(entity);

        return mapper.map(entity);
    }

    // PATCH
    @Transactional(readOnly = true)
    public TaskResponse changeStatus(Long id, TaskPatchStatusRequest request) throws TaskNotFoundException {
        TaskEntity entity = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        entity.setStatus(request.status());

        repository.save(entity);

        return mapper.map(entity);
    }

    // DELETE
    @Transactional
    public void deleteTask(Long id) throws TaskNotFoundException {
        TaskEntity entity = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        repository.delete(entity);
    }
}