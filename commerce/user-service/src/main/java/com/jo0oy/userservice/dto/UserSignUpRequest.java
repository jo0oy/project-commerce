package com.jo0oy.userservice.dto;

public record UserSignUpRequest(
    String name,
    String email,
    String password
) {
}
