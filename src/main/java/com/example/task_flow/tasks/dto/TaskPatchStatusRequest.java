package com.example.task_flow.tasks.dto;

import com.example.task_flow.tasks.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskPatchStatusRequest(

        @NotNull(message = "Статус не должен быть пустым")
        TaskStatus status
) {}
