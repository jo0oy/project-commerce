package com.jo0oy.couponservice.dto;

import lombok.Builder;

@Builder
public record CouponIssueRequestMessage(
    Long userId,
    Long policyId
) {
}
