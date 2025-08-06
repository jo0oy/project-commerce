package com.jo0oy.userservice.exception;

public class DuplicateUserException extends RuntimeException {
    public DuplicateUserException() {
        super("User already exists with email");
    }

    public DuplicateUserException(String message) {
        super(message);
    }
}
