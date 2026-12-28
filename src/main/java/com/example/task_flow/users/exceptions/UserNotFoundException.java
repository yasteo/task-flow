package com.example.task_flow.users.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String username) {
        super("Нет пользователя с именем " + username);
    }
}
