package com.example.task_flow.tasks.dto;

import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;

import java.time.Instant;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        Instant deadline,
        Instant createdAt,
        Instant updatedAt,
        Long projectId
) {}