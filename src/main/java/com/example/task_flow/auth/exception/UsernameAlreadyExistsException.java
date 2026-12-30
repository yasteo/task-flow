package com.example.task_flow.auth.exception;

public class UsernameAlreadyExistsException extends AlreadyExistsException {
    public UsernameAlreadyExistsException(String username) {
        super("Пользователи с логином " + username + " уже существует");
    }
}
