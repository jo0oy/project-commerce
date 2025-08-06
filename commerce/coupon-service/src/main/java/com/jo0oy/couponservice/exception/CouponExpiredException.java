package com.jo0oy.couponservice.exception;

public class CouponExpiredException extends RuntimeException {
    public CouponExpiredException() {
        super("만료된 쿠폰입니다.");
    }

    public CouponExpiredException(String message) {
    }
}
