package com.example.task_flow.auth.dto;

import com.example.task_flow.common.validation.ByteSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Логин не должен быть пустым")
        @Size(min = 4, max = 128, message = "Размер логина от 4 до 128 символов")
        String username,

        @NotBlank(message = "Пароль не должен быть пустым")
        @ByteSize(max = 72, message = "Пароль не должен превышать 72 байта")
        String password
) {}
