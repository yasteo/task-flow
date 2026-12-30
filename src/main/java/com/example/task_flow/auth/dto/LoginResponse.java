package com.example.task_flow.auth.dto;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.List;

public record LoginResponse(
        Long id,
        String username,
        String email,
        List<String> roles
) {
}
