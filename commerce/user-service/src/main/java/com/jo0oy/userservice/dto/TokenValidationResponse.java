package com.jo0oy.userservice.dto;

import lombok.Builder;

@Builder
public record TokenValidationResponse(
    String email,
    Boolean valid,
    String role
) {
}
