package com.example.task_flow.auth.mapper;

import com.example.task_flow.security.CustomUserDetails;
import com.example.task_flow.auth.dto.LoginResponse;
import com.example.task_flow.auth.dto.RegisterRequest;
import com.example.task_flow.auth.dto.RegisterResponse;
import com.example.task_flow.users.entity.UserEntity;
import com.example.task_flow.users.enums.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuthMapper {

    public UserEntity map(RegisterRequest request) {
        return new UserEntity(
                null,
                request.username(),
                request.email(),
                request.password(),
                UserRole.USER
        );
    }

    public RegisterResponse map(UserEntity entity) {
        return new RegisterResponse(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                List.of(entity.getRole().getAuthority())
        );
    }

    public LoginResponse map(CustomUserDetails details) {
        return new LoginResponse(
                details.getId(),
                details.getUsername(),
                details.getEmail(),
                details.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList()
        );
    }
}
