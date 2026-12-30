package com.example.task_flow.auth.dto;

import com.example.task_flow.users.enums.UserRole;

import java.util.List;

public record RegisterResponse(
        Long id,
        String username,
        String email,
        List<String> roles
) {}
