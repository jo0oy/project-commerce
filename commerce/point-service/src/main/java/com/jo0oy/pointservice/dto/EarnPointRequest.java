package com.jo0oy.pointservice.dto;

public record EarnPointRequest(
    Long amount,
    String description
) {
}
