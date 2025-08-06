package com.jo0oy.couponservice.dto;

import com.jo0oy.couponservice.domain.Coupon;

public record CouponListRequest(
    Coupon.Status status,
    Integer page,
    Integer size
) {
}
