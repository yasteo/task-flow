package com.example.task_flow.tasks.dto;

import com.example.task_flow.tasks.enums.TaskStatus;

public record TaskPatchStatusRequest(
        TaskStatus status
) {}
