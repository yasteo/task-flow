package com.example.task_flow.projects.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

public record ProjectPostRequest(
        @NotBlank(message = "Название не должно быть пустым")
        @Length(min = 1, max = 128, message = "Размер названия от 1 до 128 символов")
        String name,

        @Nullable
        @Length(max = 1024, message = "Размер описания не больше 1024 символов")
        String description
) {
}
