package com.jo0oy.couponservice.controller.v3;

import com.jo0oy.couponservice.dto.CouponIssueRequest;
import com.jo0oy.couponservice.dto.CouponResponse;
import com.jo0oy.couponservice.dto.CouponUseRequest;
import com.jo0oy.couponservice.service.v3.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("couponApiControllerV3")
@RequiredArgsConstructor
@RequestMapping("/api/v3/coupons")
public class CouponApiController {

    private final CouponService couponService;

    @PostMapping("/issue")
    public ResponseEntity<Void> issueCoupon(@RequestBody CouponIssueRequest request) {
        couponService.requestCouponIssue(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .build();
    }

    @PostMapping("/{couponId}/use")
    public ResponseEntity<CouponResponse> useCoupon(@PathVariable("couponId") Long couponId, @RequestBody CouponUseRequest request) {
        CouponResponse data = couponService.useCoupon(couponId, request.orderId());

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(data);
    }

    @PostMapping("/{couponId}/cancel")
    public ResponseEntity<Void> cancelCoupon(@PathVariable("couponId") Long couponId) {
        couponService.cancelCoupon(couponId);

        return ResponseEntity
            .status(HttpStatus.OK)
            .build();
    }

    @GetMapping("/{couponId}")
    public ResponseEntity<CouponResponse> getCoupon(@PathVariable("couponId") Long couponId) {
        CouponResponse data = couponService.getCouponById(couponId);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(data);
    }
}
