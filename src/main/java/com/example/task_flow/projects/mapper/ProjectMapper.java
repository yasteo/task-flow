package com.example.task_flow.projects.mapper;

import com.example.task_flow.projects.dto.ProjectPostRequest;
import com.example.task_flow.projects.dto.ProjectResponse;
import com.example.task_flow.projects.entity.ProjectEntity;
import org.springframework.stereotype.Component;


@Component
public class ProjectMapper {
    public ProjectEntity map(ProjectPostRequest request) {
        return new ProjectEntity(
                null,
                request.name(),
                request.description()
        );
    }

    public ProjectResponse map(ProjectEntity entity) {
        return new ProjectResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
