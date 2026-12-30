package com.example.task_flow.auth.dto;

import com.example.task_flow.common.validation.ByteSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Логин не должен быть пустым")
        @Size(min = 4, max = 128, message = "Длина логина от 4 до 128 символов")
        String username,

        @NotBlank(message = "Почта не должна быть пустой")
        @Email(message = "Неправильный почтовый адрес")
        @Size(max = 128, message = "Длина почты до 128 символов")
        String email,

        @NotBlank(message = "Пароль не должен быть пустым")
        @ByteSize(max = 72, message = "Пароль не должен превышать 72 байта")
        @Size(min = 8, max = 32, message = "Длина пароля от 8 до 32 символов")
        String password
) {}
