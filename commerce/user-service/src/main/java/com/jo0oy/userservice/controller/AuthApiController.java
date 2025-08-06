package com.jo0oy.userservice.controller;

import com.jo0oy.userservice.dto.TokenRequest;
import com.jo0oy.userservice.dto.TokenValidationResponse;
import com.jo0oy.userservice.dto.UserLoginRequest;
import com.jo0oy.userservice.dto.TokenResponse;
import com.jo0oy.userservice.service.JWTService;
import com.jo0oy.userservice.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class AuthApiController {

    private final UserService userService;
    private final JWTService jwtService;

    public AuthApiController(UserService userService, JWTService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody UserLoginRequest request) {
        var authenticatedUser= userService.authenticate(request.email(), request.password());
        var token = jwtService.generateToken(authenticatedUser);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(new TokenResponse(token));
    }

    @PostMapping("/token/validate")
    public ResponseEntity<TokenValidationResponse> validateToken(@RequestBody TokenRequest request) {
        var claims = jwtService.validateToken(request.token());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                TokenValidationResponse.builder()
                    .email(claims.getSubject())
                    .valid(true)
                    .role(claims.get("role").toString())
                    .build()
            );
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<TokenResponse> refreshToken(@RequestBody TokenRequest request) {
        var token = jwtService.refreshToken(request.token());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                TokenResponse.builder()
                    .token(token)
                    .build()
            );
    }

}
