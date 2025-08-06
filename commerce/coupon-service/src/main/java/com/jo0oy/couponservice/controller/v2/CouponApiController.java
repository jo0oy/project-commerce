package com.jo0oy.couponservice.controller.v2;

import com.jo0oy.couponservice.dto.CouponIssueRequest;
import com.jo0oy.couponservice.dto.CouponResponse;
import com.jo0oy.couponservice.dto.CouponUseRequest;
import com.jo0oy.couponservice.service.v2.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("couponApiControllerV2")
@RequiredArgsConstructor
@RequestMapping("/api/v2/coupons")
public class CouponApiController {

    private final CouponService couponService;

    @PostMapping
    public ResponseEntity<CouponResponse> issueCoupon(@RequestBody CouponIssueRequest request) {
        var coupon = couponService.issueCoupon(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                CouponResponse.from(coupon)
            );
    }

    @PostMapping("/{couponId}/use")
    public ResponseEntity<Void> useCoupon(
        @PathVariable("couponId") Long couponId,
        @RequestBody CouponUseRequest request
    ) {
        couponService.useCoupon(couponId, request.orderId());

        return ResponseEntity
            .status(HttpStatus.OK)
            .build();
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
        var couponResponse = couponService.getCouponById(couponId);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(couponResponse);
    }
}
