package com.example.task_flow.auth.service;

import com.example.task_flow.auth.dto.LoginRequest;
import com.example.task_flow.auth.dto.LoginResponse;
import com.example.task_flow.auth.dto.RegisterRequest;
import com.example.task_flow.auth.dto.RegisterResponse;
import com.example.task_flow.auth.exception.EmailAlreadyExistsException;
import com.example.task_flow.auth.exception.UsernameAlreadyExistsException;
import com.example.task_flow.security.CustomUserDetails;
import com.example.task_flow.users.entity.UserEntity;
import com.example.task_flow.auth.mapper.AuthMapper;
import com.example.task_flow.users.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository repository;
    private final AuthMapper mapper;
    private final PasswordEncoder encoder;
    private final AuthenticationManager manager;

    public AuthService(
            UserRepository repository,
            AuthMapper mapper,
            PasswordEncoder encoder,
            AuthenticationManager manager
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.encoder = encoder;
        this.manager = manager;
    }


    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (repository.existsByUsername(request.username())) {
            throw new UsernameAlreadyExistsException(request.username());
        }

        if (repository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }

        UserEntity entity = mapper.map(request);

        String rawPassword = entity.getPassword();
        String encodedPassword = encoder.encode(rawPassword);

        entity.setPassword(encodedPassword);

        repository.save(entity);

        return mapper.map(entity);
    }

    public LoginResponse login(@Valid LoginRequest request) {
        Authentication authenticationRequest = UsernamePasswordAuthenticationToken.unauthenticated(
                request.username(),
                request.password()
        );

        Authentication authenticationResult = manager.authenticate(authenticationRequest);

        CustomUserDetails user = (CustomUserDetails) authenticationResult.getPrincipal();

        return mapper.map(user);
    }
}
