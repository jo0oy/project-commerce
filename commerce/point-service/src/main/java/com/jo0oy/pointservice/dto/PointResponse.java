package com.jo0oy.pointservice.dto;

import com.jo0oy.pointservice.domain.Point;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PointResponse(
    Long id,
    Long userId,
    Long amount,
    String type,
    String description,
    Long balanceSnapshot,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {

    public static PointResponse from(Point point) {
        return PointResponse.builder()
            .id(point.getId())
            .userId(point.getUserId())
            .amount(point.getAmount())
            .type(point.getType().name())
            .description(point.getDescription())
            .balanceSnapshot(point.getBalanceSnapshot())
            .createdAt(point.getCreatedAt())
            .updatedAt(point.getUpdatedAt())
            .build();
    }
}
