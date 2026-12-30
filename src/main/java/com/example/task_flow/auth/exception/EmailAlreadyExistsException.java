package com.example.task_flow.auth.exception;

public class EmailAlreadyExistsException extends AlreadyExistsException {
    public EmailAlreadyExistsException(String email) {
        super("Почта " + email + " уже зарегистрирована");
    }
}
