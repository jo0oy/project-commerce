package com.jo0oy.userservice.exception;

public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException() {
        super("Invalid credentials");
    }

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
