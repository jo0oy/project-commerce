package com.jo0oy.userservice.dto;

import lombok.Builder;

@Builder
public record TokenResponse(
    String token
) {
}
