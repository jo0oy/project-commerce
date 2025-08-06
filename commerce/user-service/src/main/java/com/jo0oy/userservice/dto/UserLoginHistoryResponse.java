package com.jo0oy.userservice.dto;

import com.jo0oy.userservice.domain.UserLoginHistory;

import java.time.LocalDateTime;

public record UserLoginHistoryResponse(
    Long id,
    LocalDateTime loginTime,
    String ipAddress
) {
    public static UserLoginHistoryResponse from(UserLoginHistory userLoginHistory) {
        return new UserLoginHistoryResponse(
            userLoginHistory.getId(),
            userLoginHistory.getLoginTime(),
            userLoginHistory.getIpAddress()
        );
    }
}
