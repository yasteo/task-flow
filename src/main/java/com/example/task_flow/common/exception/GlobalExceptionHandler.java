package com.example.task_flow.common.exception;

import com.example.task_flow.auth.exception.AlreadyExistsException;
import com.example.task_flow.projects.exception.ProjectNotEmptyException;
import com.example.task_flow.projects.exception.ProjectNotFoundException;
import com.example.task_flow.tasks.exception.InvalidTaskStatusException;
import com.example.task_flow.tasks.exception.TaskNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TaskNotFoundException.class)
    public ProblemDetail handleTaskNotFoundException(TaskNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        problem.setTitle("Задача не найдена");
        problem.setProperty("code", "TASK_NOT_FOUND");

        return problem;
    }

    @ExceptionHandler(InvalidTaskStatusException.class)
    public ProblemDetail handleInvalidTaskStatusException(InvalidTaskStatusException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );

        problem.setTitle("Нельзя изменить статус");
        problem.setProperty("code", "INVALID_TASK_STATUS");

        return problem;
    }

    @ExceptionHandler(ProjectNotFoundException.class)
    public ProblemDetail handleProjectNotFoundException(ProjectNotFoundException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        problem.setTitle("Проект не найден");
        problem.setProperty("code", "PROJECT_NOT_FOUND");

        return problem;
    }

    @ExceptionHandler(ProjectNotEmptyException.class)
    public ProblemDetail handleProjectNotEmptyException(ProjectNotEmptyException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );

        problem.setTitle("Нельзя удалить проект");
        problem.setProperty("code", "PROJECT_NOT_EMPTY");

        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        Map<String, List<String>> errors = new HashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.computeIfAbsent(
                                error.getField(),
                                key -> new ArrayList<>()
                        ).add(error.getDefaultMessage())
                );

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Одно или несколько полей содержат ошибки"
        );

        problem.setTitle("Ошибка валидации");
        problem.setProperty("code", "VALIDATION_ERROR");
        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleHttpMessageNotReadableException(HttpMessageNotReadableException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Не удалось прочитать JSON"
        );

        problem.setTitle("Неправильный JSON");
        problem.setProperty("code", "HTTP_MESSAGE_NOT_READABLE");

        return problem;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentialsException(BadCredentialsException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Неправильный логин или пароль"
        );

        problem.setTitle("Неверные данные");
        problem.setProperty("code", "BAD_CREDENTIALS");

        return problem;
    }

    @ExceptionHandler(AlreadyExistsException.class)
    public ProblemDetail handleUsernameAlreadyExistsException(AlreadyExistsException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );

        problem.setTitle("Данные уже зарегистрированы");
        problem.setProperty("code", "ALREADY_EXISTS");

        return problem;
    }
}

