package com.example.task_flow.security;

import com.example.task_flow.users.entity.UserEntity;
import com.example.task_flow.users.exceptions.UserNotFoundException;
import com.example.task_flow.users.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository repository;


    public CustomUserDetailsService(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserEntity entity = repository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));

        return new CustomUserDetails(entity);
    }
}
