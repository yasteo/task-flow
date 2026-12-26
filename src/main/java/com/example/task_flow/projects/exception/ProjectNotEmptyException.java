package com.example.task_flow.projects.exception;

public class ProjectNotEmptyException extends RuntimeException {
    public ProjectNotEmptyException(Long id) {
        super("Проект с ID " + id + " содержит задачи");
    }
}
