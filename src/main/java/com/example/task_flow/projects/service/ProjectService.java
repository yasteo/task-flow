package com.example.task_flow.projects.service;

import com.example.task_flow.pages.PageResponse;
import com.example.task_flow.projects.dto.ProjectPostRequest;
import com.example.task_flow.projects.dto.ProjectPutRequest;
import com.example.task_flow.projects.dto.ProjectResponse;
import com.example.task_flow.projects.entity.ProjectEntity;
import com.example.task_flow.projects.exception.ProjectNotEmptyException;
import com.example.task_flow.projects.exception.ProjectNotFoundException;
import com.example.task_flow.projects.mapper.ProjectMapper;
import com.example.task_flow.projects.repository.ProjectRepository;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.mapper.TaskMapper;
import com.example.task_flow.tasks.repository.TaskRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final ProjectMapper projectMapper;
    private final TaskMapper taskMapper;

    public ProjectService(
            ProjectRepository projectRepository,
            TaskRepository taskRepository,
            ProjectMapper projectMapper,
            TaskMapper taskMapper
    ) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.projectMapper = projectMapper;
        this.taskMapper = taskMapper;
    }

    // GET
    public PageResponse<ProjectResponse> getAllProjects(Pageable pageable) {
        return PageResponse.from(projectRepository.findAll(pageable).map(projectMapper::map));
    }

    public ProjectEntity getEntityById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
    }

    public ProjectResponse getProjectById(Long id) {
        return projectMapper.map(getEntityById(id));
    }

    public PageResponse<TaskResponse> getTasksByProjectId(Pageable pageable, Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ProjectNotFoundException(id);
        }

        return PageResponse.from(taskRepository.findAllByProject_Id(pageable, id).map(taskMapper::map));
    }

    // POST
    @Transactional
    public ProjectResponse createNewProject(ProjectPostRequest request) {
        ProjectEntity entity = projectMapper.map(request);

        ProjectEntity saved = projectRepository.save(entity);

        return projectMapper.map(saved);
    }

    // PUT
    @Transactional
    public ProjectResponse editProject(Long id, ProjectPutRequest request) {
        ProjectEntity entity = getEntityById(id);

        entity.setName(request.name());
        entity.setDescription(request.description());
        entity.setUpdatedAt(Instant.now());

        ProjectEntity saved = projectRepository.save(entity);

        return projectMapper.map(saved);
    }

    // DELETE
    @Transactional
    public void deleteProject(Long id) {
        ProjectEntity entity = getEntityById(id);

        if (taskRepository.existsByProject_Id(id)) {
            throw new ProjectNotEmptyException(id);
        }

        projectRepository.delete(entity);
    }
}
