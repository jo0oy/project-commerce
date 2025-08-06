package com.jo0oy.couponservice.dto;

import com.jo0oy.couponservice.domain.Coupon;
import com.jo0oy.couponservice.domain.CouponPolicy;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CouponResponse(
    Long id,
    Long userId,
    String couponCode,
    CouponPolicy.DiscountType discountType,
    int discountValue,
    int minimumOrderAmount,
    int maximumDiscountAmount,
    LocalDateTime validFrom,
    LocalDateTime validUntil,
    Coupon.Status status,
    Long orderId,
    LocalDateTime usedAt
) {
    public static CouponResponse from(Coupon coupon) {
        var couponPolicy = coupon.getCouponPolicy();
        return CouponResponse.builder()
            .id(coupon.getId())
            .userId(coupon.getUserId())
            .couponCode(coupon.getCouponCode())
            .discountType(couponPolicy.getDiscountType())
            .discountValue(couponPolicy.getDiscountValue())
            .minimumOrderAmount(couponPolicy.getMinimumOrderAmount())
            .maximumDiscountAmount(couponPolicy.getMaximumDiscountAmount())
            .validFrom(couponPolicy.getStartTime())
            .validUntil(couponPolicy.getEndTime())
            .status(coupon.getStatus())
            .orderId(coupon.getOrderId())
            .usedAt(coupon.getUsedAt())
            .build();
    }
}
