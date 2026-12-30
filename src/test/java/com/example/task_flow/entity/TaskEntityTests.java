package com.example.task_flow.entity;

import com.example.task_flow.tasks.entity.TaskEntity;
import com.example.task_flow.tasks.enums.TaskPriority;
import com.example.task_flow.tasks.enums.TaskStatus;
import com.example.task_flow.tasks.exception.InvalidTaskStatusException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

class TaskEntityTests {
    private TaskEntity task(TaskStatus status) {
        return new TaskEntity(1L, "Build", null, status, TaskPriority.MEDIUM, null, null);
    }

    @ParameterizedTest
    @CsvSource({"TODO, IN_PROGRESS", "IN_PROGRESS, DONE", "DONE, IN_PROGRESS",
            "IN_PROGRESS, TODO", "TODO, TODO", "IN_PROGRESS, IN_PROGRESS", "DONE, DONE"})
    void allowsValidTransitions(TaskStatus from, TaskStatus to) {
        var task = task(from);
        task.setStatus(to);
        assertThat(task.getStatus()).isEqualTo(to);
    }

    @ParameterizedTest
    @CsvSource({"TODO, DONE", "DONE, TODO"})
    void rejectsSkippingInProgressWithoutChangingStatus(TaskStatus from, TaskStatus to) {
        var task = task(from);
        assertThatThrownBy(() -> task.setStatus(to))
                .isInstanceOf(InvalidTaskStatusException.class)
                .hasMessageContaining(from + " на " + to);
        assertThat(task.getStatus()).isEqualTo(from);
    }
}
