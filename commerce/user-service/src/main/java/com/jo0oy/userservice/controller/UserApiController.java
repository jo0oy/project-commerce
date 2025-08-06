package com.jo0oy.userservice.controller;

import com.jo0oy.userservice.dto.*;
import com.jo0oy.userservice.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserApiController {

    private final UserService userService;

    public UserApiController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<UserResponse> signUp(@RequestBody UserSignUpRequest request) {
        var user = userService.createUser(request.email(), request.password(), request.name());

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                UserResponse.from(user)
            );
    }

    @GetMapping("/me")
    public ResponseEntity<?> getProfile(
        @RequestHeader("X-USER-ID") Long userId) {

        var user = userService.getUserById(userId);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(UserResponse.from(user));
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(
        @RequestHeader("X-USER-ID") Long userId,
        @RequestBody UserUpdateRequest request) {

        var user = userService.updateUser(userId, request.name());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(UserResponse.from(user));
    }

    @PostMapping("/me/password")
    public ResponseEntity<?> changePassword(
        @RequestHeader("X-USER-ID") Long userId,
        @RequestBody PasswordChangeRequest request) {

        userService.changePassword(userId, request.currentPassword(), request.newPassword());

        return ResponseEntity
            .status(HttpStatus.OK)
            .build();
    }

    @GetMapping("/me/login-history")
    public ResponseEntity<List<UserLoginHistoryResponse>> getLoginHistory(
        @RequestHeader("X-USER-ID") Long userId) {

        var loginHistoryList = userService.getUserLoginHistory(userId)
            .stream()
            .map(UserLoginHistoryResponse::from)
            .toList();

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(loginHistoryList);
    }

}
