package com.jo0oy.pointservice.controller.v2;

import com.jo0oy.pointservice.config.UserIdInterceptor;
import com.jo0oy.pointservice.dto.*;
import com.jo0oy.pointservice.service.v2.PointRedisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v2/points")
public class PointApiController {

    private final PointRedisService pointRedisService;

    public PointApiController(PointRedisService pointRedisService) {
        this.pointRedisService = pointRedisService;
    }

    @PostMapping("/earn")
    public ResponseEntity<PointResponse> earnPoint(@RequestBody EarnPointRequest request) {
        var data = pointRedisService.earnPoint(UserIdInterceptor.getCurrentUserId(), request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                PointResponse.from(data)
            );
    }

    @PostMapping("/use")
    public ResponseEntity<PointResponse> usePoint(@RequestBody UsePointRequest request) {
        var data = pointRedisService.usePoint(UserIdInterceptor.getCurrentUserId(), request);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                PointResponse.from(data)
            );
    }

    @PostMapping("/cancel")
    public ResponseEntity<PointResponse> cancelPoint(@RequestBody CancelPointRequest request) {
        var data = pointRedisService.cancelPoint(request);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                PointResponse.from(data)
            );
    }

    @GetMapping("/balance")
    public ResponseEntity<PointBalanceResponse> getBalance() {
        var data = pointRedisService.getBalance(UserIdInterceptor.getCurrentUserId());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                new PointBalanceResponse(data)
            );
    }
}
