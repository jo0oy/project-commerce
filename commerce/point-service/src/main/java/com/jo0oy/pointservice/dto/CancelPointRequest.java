package com.jo0oy.pointservice.dto;

public record CancelPointRequest(
    Long pointId,
    String description
) {
}
