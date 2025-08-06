package com.jo0oy.userservice.exception;

public class TokenValidationErrorException extends RuntimeException {

    public TokenValidationErrorException(String message) {
        super("token validation error : " + message);
    }

}
