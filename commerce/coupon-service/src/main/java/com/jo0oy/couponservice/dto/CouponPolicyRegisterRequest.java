package com.jo0oy.couponservice.dto;

import com.jo0oy.couponservice.domain.CouponPolicy;

import java.time.LocalDateTime;

public record CouponPolicyRegisterRequest(
    String name,
    String description,
    CouponPolicy.DiscountType discountType,
    Integer discountValue,
    Integer minimumOrderAmount,
    Integer maximumDiscountAmount,
    Integer totalQuantity,
    LocalDateTime startTime,
    LocalDateTime endTime
) {
    public CouponPolicy toEntity() {
        return CouponPolicy.builder()
            .name(name)
            .description(description)
            .discountType(discountType)
            .discountValue(discountValue)
            .minimumOrderAmount(minimumOrderAmount)
            .maximumDiscountAmount(maximumDiscountAmount)
            .totalQuantity(totalQuantity)
            .startTime(startTime)
            .endTime(endTime)
            .build();
    }
}
