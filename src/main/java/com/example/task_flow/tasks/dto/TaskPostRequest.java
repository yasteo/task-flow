package com.example.task_flow.tasks.dto;

import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.Length;

import java.time.Instant;

public record TaskPostRequest(

        @NotBlank(message = "Название не может быть пустым")
        @Length(min = 1, max = 128, message = "Размер названия от 1 до 128 символов")
        String title,

        @Nullable
        @Length(max = 1024, message = "Размер описания не больше 1024 символов")
        String description,

        @NotNull(message = "Статус не должен быть пустым")
        TaskStatus status,

        @NotNull(message = "Приоритет не должен быть пустым")
        TaskPriority priority,

        @Nullable
        @Future(message = "Нельзя поставить дедлайн в прошлом")
        Instant deadline,

        @Nullable
        @Positive(message = "ID проекта должен быть положительным")
        Long projectId
) {}
