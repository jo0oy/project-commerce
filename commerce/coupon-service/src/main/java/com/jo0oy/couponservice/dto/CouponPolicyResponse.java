package com.jo0oy.couponservice.dto;

import com.jo0oy.couponservice.domain.CouponPolicy;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CouponPolicyResponse(
    Long id,
    String name,
    String description,
    CouponPolicy.DiscountType discountType,
    Integer discountValue,
    Integer minimumOrderAmount,
    Integer maximumDiscountAmount,
    Integer totalQuantity,
    LocalDateTime startTime,
    LocalDateTime endTime,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    public static CouponPolicyResponse from(CouponPolicy couponPolicy) {
        return CouponPolicyResponse.builder()
            .id(couponPolicy.getId())
            .name(couponPolicy.getName())
            .description(couponPolicy.getDescription())
            .discountType(couponPolicy.getDiscountType())
            .discountValue(couponPolicy.getDiscountValue())
            .minimumOrderAmount(couponPolicy.getMinimumOrderAmount())
            .maximumDiscountAmount(couponPolicy.getMaximumDiscountAmount())
            .totalQuantity(couponPolicy.getTotalQuantity())
            .startTime(couponPolicy.getStartTime())
            .endTime(couponPolicy.getEndTime())
            .createdAt(couponPolicy.getCreatedAt())
            .updatedAt(couponPolicy.getUpdatedAt())
            .build();
    }
}
