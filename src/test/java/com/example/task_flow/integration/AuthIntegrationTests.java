package com.example.task_flow.integration;

import com.example.task_flow.testconfig.PostgresTest;
import com.example.task_flow.auth.dto.LoginRequest;
import com.example.task_flow.auth.dto.RegisterRequest;
import com.example.task_flow.users.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTest.class)
@Transactional
class AuthIntegrationTests {
    private static final String USERS = "/api/v1/auth/";
    private static final RegisterRequest USER = new RegisterRequest("tester", "tester@example.org", "test-password");

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired EntityManager entityManager;

    private ResultActions register(RegisterRequest request) throws Exception {
        return mvc.perform(post(USERS + "register").contentType(APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(request)));
    }

    private ResultActions login(String username, String password) throws Exception {
        return mvc.perform(post(USERS + "login").contentType(APPLICATION_JSON)
                .content(mapper.writeValueAsBytes(new LoginRequest(username, password))));
    }

    @Test
    void registersThenAuthenticatesThroughLoginAndBasic() throws Exception {
        var response = register(USER).andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.roles", hasSize(1)))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_USER"))
                .andReturn().getResponse();

        entityManager.flush();
        entityManager.clear();
        var saved = users.findByUsername(USER.username()).orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo(USER.password());
        assertThat(encoder.matches(USER.password(), saved.getPassword())).isTrue();
        assertThat(saved.getEmail()).isEqualTo(USER.email());
        assertThat(mapper.readTree(response.getContentAsByteArray()).get("id").asLong()).isEqualTo(saved.getId());

        login(USER.username(), USER.password()).andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(USER.username()))
                .andExpect(jsonPath("$.email").value(USER.email()))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(get("/api/v1/tasks")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/tasks").with(httpBasic(USER.username(), "wrong-password")))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/tasks").with(httpBasic(USER.username(), USER.password())))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @CsvSource({"tester, other@example.org", "other, tester@example.org"})
    void rejectsDuplicateUsernameOrEmail(String username, String email) throws Exception {
        register(USER).andExpect(status().isCreated());
        register(new RegisterRequest(username, email, USER.password()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_EXISTS"));
        assertThat(users.count()).isEqualTo(1);
    }

    @ParameterizedTest
    @CsvSource({"tester, wrong-password", "unknown, test-password"})
    void rejectsBadCredentials(String username, String password) throws Exception {
        register(USER).andExpect(status().isCreated());
        login(username, password).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("BAD_CREDENTIALS"));
    }

    @Test
    void returnsAllValidationErrorsWithoutCreatingUser() throws Exception {
        register(new RegisterRequest("abc", "invalid", ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.username", hasSize(1)))
                .andExpect(jsonPath("$.errors.email", hasSize(1)))
                .andExpect(jsonPath("$.errors.password", hasSize(2)));
        assertThat(users.count()).isZero();
    }

    @Test
    void checksUtf8ByteLimitOnBothEndpoints() throws Exception {
        String valid = "界".repeat(24);
        String tooLong = valid + "a";
        register(new RegisterRequest(USER.username(), USER.email(), tooLong))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password", hasSize(1)));
        register(new RegisterRequest(USER.username(), USER.email(), valid)).andExpect(status().isCreated());
        login(USER.username(), valid).andExpect(status().isOk());
        login(USER.username(), tooLong).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password", hasSize(1)));
    }
}
