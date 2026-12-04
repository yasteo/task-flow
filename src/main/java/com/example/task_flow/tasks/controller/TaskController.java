package com.example.task_flow.tasks.controller;

import com.example.task_flow.tasks.dto.TaskPostRequest;
import com.example.task_flow.tasks.dto.TaskResponse;
import com.example.task_flow.tasks.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@Controller
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    // GET
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks() {
        List<TaskResponse> tasks = service.getAllTasks();

        return ResponseEntity.ok(tasks);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable("id") Long id) {
        TaskResponse task = service.getTaskById(id);

        return ResponseEntity.ok(task);
    }

    // POST
    @PostMapping
    public ResponseEntity<TaskResponse> createNewTask(@RequestBody TaskPostRequest request) {
        TaskResponse task = service.createNewTask(request);

        return ResponseEntity
                .created(URI.create("/api/v1/tasks/" + task.id()))
                .body(task);
    }
}
