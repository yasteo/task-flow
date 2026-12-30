package com.example.task_flow.tasks.controller;

import com.example.task_flow.common.pagination.PageResponse;
import com.example.task_flow.tasks.dto.TaskPatchStatusRequest;
import com.example.task_flow.tasks.dto.TaskPostRequest;
import com.example.task_flow.tasks.dto.TaskPutRequest;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.service.TaskService;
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
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    // GET
    @GetMapping
    public ResponseEntity<PageResponse<TaskResponse>> getAllTasks(
            @PageableDefault(
                    sort = "id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        PageResponse<TaskResponse> tasks = service.getAllTasks(pageable);

        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(
            @Positive(message = "ID должен быть положительным") @PathVariable("id") Long id
    ) {
        TaskResponse task = service.getTaskById(id);

        return ResponseEntity.ok(task);
    }

    // POST
    @PostMapping
    public ResponseEntity<TaskResponse> createNewTask(
            @Valid @RequestBody TaskPostRequest request
    ) {
        TaskResponse task = service.createNewTask(request);

        return ResponseEntity
                .created(URI.create("/api/v1/tasks/" + task.id()))
                .body(task);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> editTask(
            @Positive(message = "ID должен быть положительным") @PathVariable("id") Long id,
            @Valid @RequestBody TaskPutRequest request
    ) {
        TaskResponse task = service.editTask(id, request);

        return ResponseEntity.ok(task);
    }

    // PATCH
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> changeStatus(
            @Positive(message = "ID должен быть положительным") @PathVariable("id") Long id,
            @Valid @RequestBody TaskPatchStatusRequest request
    ) {
        TaskResponse task = service.changeStatus(id, request);

        return ResponseEntity.ok(task);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @Positive(message = "ID должен быть положительным") @PathVariable("id") Long id
    ) {
        service.deleteTask(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}