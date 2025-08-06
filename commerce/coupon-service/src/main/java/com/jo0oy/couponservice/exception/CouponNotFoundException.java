package com.jo0oy.couponservice.exception;

public class CouponNotFoundException extends RuntimeException {
    public CouponNotFoundException() {
        super("쿠폰이 존재하지 않거나 접근 권한이 없습니다.");
    }

    public CouponNotFoundException(String message) {
        super(message);
    }
}
