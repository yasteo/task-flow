package com.example.task_flow.tasks.mapper;

import com.example.task_flow.tasks.dto.TaskPostRequest;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.entity.TaskEntity;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {
    public TaskEntity map(TaskPostRequest request) {
        return new TaskEntity(
                null,
                request.title(),
                request.description(),
                request.status(),
                request.priority(),
                request.deadline(),
                null
        );
    }

    public TaskResponse map(TaskEntity entity) {
        return new TaskResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStatus(),
                entity.getPriority(),
                entity.getDeadline(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getProject() != null ? entity.getProject().getId() : null
        );
    }
}
