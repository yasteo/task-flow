package com.example.task_flow.testconfig;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class PostgresTest {

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgresContainer() {
            return new PostgreSQLContainer<>("postgres:16")
                .withDatabaseName("taskflow_test");
    }

}
