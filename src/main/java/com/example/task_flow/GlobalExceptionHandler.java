package com.example.task_flow;

import com.example.task_flow.projects.exception.ProjectNotEmptyException;
import com.example.task_flow.projects.exception.ProjectNotFoundException;
import com.example.task_flow.tasks.exception.InvalidTaskStatusException;
import com.example.task_flow.tasks.exception.TaskNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;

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
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Неправильный запрос"
        );

        problem.setTitle("Неверные входные данные");
        var errors = new HashMap<String, String>();

        exception.getBindingResult()
                .getFieldErrors().
                forEach(field -> errors.put(field.getField(), field.getDefaultMessage()));

        problem.setProperty("code", "METHOD_ARGUMENT_NOT_VALID");
        problem.setProperty("errors", errors);

        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleHttpMessageNotReadableException(HttpMessageNotReadableException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Не удалось прочитать тело запроса"
        );

        problem.setTitle("Неправильное тело запроса");
        problem.setProperty("code", "HTTP_MESSAGE_NOT_READABLE");

        return problem;
    }
}

