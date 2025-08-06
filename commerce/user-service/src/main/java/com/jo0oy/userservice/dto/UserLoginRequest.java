package com.jo0oy.userservice.dto;

public record UserLoginRequest(
    String email,
    String password
) {
}
