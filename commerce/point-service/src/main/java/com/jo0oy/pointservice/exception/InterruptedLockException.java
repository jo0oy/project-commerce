package com.jo0oy.pointservice.exception;

public class InterruptedLockException extends RuntimeException {
    public InterruptedLockException() {
        super("처리 중 오류가 발생했습니다.");
    }

    public InterruptedLockException(String message) {
        super(message);
    }
}
