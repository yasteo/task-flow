package com.example.task_flow.repository;

import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.repository.TaskRepository;
import com.example.task_flow.testconfig.PostgresTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PostgresTest.class)
public class TaskRepositoryTests {

    @Autowired
    EntityManager entityManager;

    @Autowired
    TaskRepository taskRepository;

    @Test
    void shouldSaveTaskWhenGivenValidEntity() {
        TaskEntity task = new TaskEntity(
                null,
                "Test repository",
                null,
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                null
        );

        TaskEntity saved = taskRepository.save(task);

        Long id = saved.getId();

        entityManager.flush();
        entityManager.clear();

        TaskEntity found = taskRepository.findById(id).orElseThrow();

        Assertions.assertNotNull(found);
        Assertions.assertNotNull(found.getId());
    }

}