package com.example.task_flow.repository;

import com.example.task_flow.projects.entity.ProjectEntity;
import com.example.task_flow.projects.repository.ProjectRepository;
import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.repository.TaskRepository;
import com.example.task_flow.testconfig.PostgresTest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PostgresTest.class)
class ProjectRepositoryTests {

    @Autowired
    private ProjectRepository projects;

    @Autowired
    private TaskRepository tasks;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndReloadProject() {
        var saved = projects.saveAndFlush(new ProjectEntity(null, "Release", "Version 1"));
        entityManager.clear();

        var found = projects.findById(saved.getId()).orElseThrow();

        assertThat(found.getName()).isEqualTo("Release");
        assertThat(found.getDescription()).isEqualTo("Version 1");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldOnlyFindTasksOfRequestedProject() {
        var first = projects.save(new ProjectEntity(null, "Release", null));
        var second = projects.save(new ProjectEntity(null, "Support", null));
        var empty = projects.save(new ProjectEntity(null, "Draft", null));
        tasks.save(new TaskEntity(null, "Build", null, TaskStatus.TODO, TaskPriority.HIGH, null, first));
        tasks.save(new TaskEntity(null, "Fix", null, TaskStatus.TODO, TaskPriority.HIGH, null, second));
        tasks.save(new TaskEntity(null, "Other", null, TaskStatus.TODO, TaskPriority.LOW, null, null));
        entityManager.flush();
        entityManager.clear();

        var result = tasks.findAllByProject_Id(PageRequest.of(0, 10), first.getId());

        assertThat(result.getContent()).extracting(TaskEntity::getTitle).containsExactly("Build");
        assertThat(tasks.existsByProject_Id(first.getId())).isTrue();
        assertThat(tasks.existsByProject_Id(empty.getId())).isFalse();
    }
}
