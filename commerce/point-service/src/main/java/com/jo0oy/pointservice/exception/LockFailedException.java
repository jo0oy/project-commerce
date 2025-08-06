package com.jo0oy.pointservice.exception;

public class LockFailedException extends RuntimeException {
    public LockFailedException() {
        super("현재 요청이 많아 처리할 수 없습니다. 잠시 후에 다시 시도해주세요.");
    }

    public LockFailedException(String message) {
        super(message);
    }
}
