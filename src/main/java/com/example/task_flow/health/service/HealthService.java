package com.example.task_flow.health.service;

import com.example.task_flow.health.dto.HealthResponse;
import org.springframework.stereotype.Service;

@Service
public class HealthService {
    public HealthResponse getInfo() {
        return new HealthResponse("UP", "TaskFlow");
    }
}
