package com.example.task_flow.controller;

import com.example.task_flow.health.controller.HealthController;
import com.example.task_flow.health.dto.HealthResponse;
import com.example.task_flow.health.service.HealthService;
import com.example.task_flow.security.config.SecurityConfig;
import com.example.task_flow.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(SecurityConfig.class)
@MockitoBean(types = UserRepository.class)
@WebMvcTest(HealthController.class)
public class HealthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HealthService service;

    @Test
    void getInfo_shouldReturnApplicationInfo() throws Exception {
        when(service.getInfo())
                .thenReturn(new HealthResponse("UP", "TaskFlow"));

        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.name").value("TaskFlow"));
    }
}
