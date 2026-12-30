package com.example.task_flow.projects.controller;

import com.example.task_flow.common.pagination.PageResponse;
import com.example.task_flow.projects.dto.ProjectPostRequest;
import com.example.task_flow.projects.dto.ProjectPutRequest;
import com.example.task_flow.projects.dto.ProjectResponse;
import com.example.task_flow.projects.service.ProjectService;
import com.example.task_flow.tasks.dto.TaskResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Controller
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService service;

    public ProjectController(
            ProjectService service
    ) {
        this.service = service;
    }

    // GET
    @GetMapping
    public ResponseEntity<PageResponse<ProjectResponse>> getAllProjects(
            @PageableDefault(
                    sort = "id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        PageResponse<ProjectResponse> responses = service.getAllProjects(pageable);

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(
            @Positive(message = "ID должен быть положительным") @PathVariable("id") Long id
    ) {
        ProjectResponse project = service.getProjectById(id);

        return ResponseEntity.ok(project);
    }

    @GetMapping("/{id}/tasks")
    public ResponseEntity<PageResponse<TaskResponse>> getTasksByProjectId(
            @PageableDefault(
                    sort = "id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable,
            @Positive(message = "ID должен быть положительным") @PathVariable("id") Long id) {
        PageResponse<TaskResponse> responses = service.getTasksByProjectId(pageable, id);

        return ResponseEntity.ok(responses);
    }

    // POST
    @PostMapping
    public ResponseEntity<ProjectResponse> createNewProject(
            @Valid @RequestBody ProjectPostRequest request
    ) {
        ProjectResponse response = service.createNewProject(request);

        return ResponseEntity
                .created(URI.create("/api/v1/projects/" + response.id()))
                .body(response);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> editProject(
            @Positive(message = "ID должен быть положительным") @PathVariable("id") Long id,
            @Valid @RequestBody ProjectPutRequest request
    ) {
        ProjectResponse response = service.editProject(id, request);

        return ResponseEntity.ok(response);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(
            @Positive(message = "ID должен быть положительным") @PathVariable("id") Long id
    ) {
        service.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
}