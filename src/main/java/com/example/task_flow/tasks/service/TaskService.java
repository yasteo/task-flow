package com.example.task_flow.tasks.service;

import com.example.task_flow.pages.PageResponse;
import com.example.task_flow.projects.service.ProjectService;
import com.example.task_flow.tasks.dto.TaskPatchStatusRequest;
import com.example.task_flow.tasks.dto.TaskPostRequest;
import com.example.task_flow.tasks.dto.TaskPutRequest;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.exception.InvalidTaskStatusException;
import com.example.task_flow.tasks.exception.TaskNotFoundException;
import com.example.task_flow.tasks.mapper.TaskMapper;
import com.example.task_flow.tasks.repository.TaskRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class TaskService {

    private final TaskRepository repository;
    private final TaskMapper mapper;
    private final ProjectService projects;

    public TaskService(
            TaskRepository repository,
            TaskMapper mapper,
            ProjectService projects
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.projects = projects;
    }

    // GET
    public PageResponse<TaskResponse> getAllTasks(Pageable pageable) {
        return PageResponse.from(repository.findAll(pageable).map(mapper::map));
    }

    private TaskEntity getEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public TaskResponse getTaskById(Long id) {
        TaskEntity entity = getEntityById(id);

        return mapper.map(entity);
    }

    // POST
    @Transactional
    public TaskResponse createNewTask(TaskPostRequest request) {
        TaskEntity entity = mapper.map(request);

        if (request.projectId() != null) {
            entity.setProject(projects.getEntityById(request.projectId()));
        }

        TaskEntity saved = repository.save(entity);

        return mapper.map(saved);
    }

    // PUT
    @Transactional
    public TaskResponse editTask(Long id, TaskPutRequest request) {
        TaskEntity entity = getEntityById(id);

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
    private boolean checkStatus(TaskStatus entity, TaskStatus request) {
        switch (entity) {
            case TODO -> {
                if (request == TaskStatus.DONE) {
                    throw new InvalidTaskStatusException(request, TaskStatus.IN_PROGRESS);
                }
            }
            case DONE -> {
                if (request == TaskStatus.TODO) {
                    throw new InvalidTaskStatusException(request, TaskStatus.IN_PROGRESS);
                }
            }
        }
        return true;
    }

    @Transactional
    public TaskResponse changeStatus(Long id, TaskPatchStatusRequest request) {
        TaskEntity entity = getEntityById(id);

        TaskStatus actual = entity.getStatus();
        TaskStatus wanted = request.status();

        if (checkStatus(actual, wanted)) {
            entity.setStatus(wanted);
        }

        entity.setUpdatedAt(Instant.now());

        repository.save(entity);

        return mapper.map(entity);
    }

    // DELETE
    @Transactional
    public void deleteTask(Long id) {
        TaskEntity entity = getEntityById(id);

        repository.delete(entity);
    }
}