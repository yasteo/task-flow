package com.example.task_flow.service;

import com.example.task_flow.dto.HealthResponse;
import org.springframework.stereotype.Service;

@Service
public class HealthService {
    public HealthResponse getInfo() {
        return new HealthResponse("UP", "TaskFlow");
    }
}
