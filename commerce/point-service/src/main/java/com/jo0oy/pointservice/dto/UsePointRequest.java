package com.jo0oy.pointservice.dto;

public record UsePointRequest(
    Long amount,
    String description
) {
}
