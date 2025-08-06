package com.jo0oy.userservice.dto;

public record PasswordChangeRequest(
    String currentPassword,
    String newPassword
) {
}
