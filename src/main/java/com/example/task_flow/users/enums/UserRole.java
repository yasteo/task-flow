package com.example.task_flow.users.enums;

import org.springframework.security.core.GrantedAuthority;

public enum UserRole implements GrantedAuthority {
    USER,
    ADMIN;


    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
