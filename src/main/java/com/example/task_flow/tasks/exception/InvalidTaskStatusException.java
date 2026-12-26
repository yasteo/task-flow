package com.example.task_flow.tasks.exception;

import com.example.task_flow.tasks.enums.TaskStatus;

public class InvalidTaskStatusException extends RuntimeException {
    public InvalidTaskStatusException(
            TaskStatus actual,
            TaskStatus wanted
    ) {
        super("Нельзя изменить статус " + actual + " на " + wanted);
    }
}
