package com.jo0oy.couponservice.exception;

public class CouponAlreadyUsedException extends RuntimeException {
    public CouponAlreadyUsedException() {
        super("이미 사용된 쿠폰입니다.");
    }

    public CouponAlreadyUsedException(String message) {
        super(message);
    }
}
