package com.example.task_flow.health.controller;

import com.example.task_flow.health.dto.HealthResponse;
import com.example.task_flow.health.service.HealthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/v1/health")
public class HealthController {

    private final HealthService service;

    public HealthController(HealthService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<HealthResponse> getInfo() {
        HealthResponse response = service.getInfo();

        return ResponseEntity.ok(response);
    }
}
