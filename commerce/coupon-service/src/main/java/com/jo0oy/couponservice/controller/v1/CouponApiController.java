package com.jo0oy.couponservice.controller.v1;

import com.jo0oy.couponservice.dto.CouponIssueRequest;
import com.jo0oy.couponservice.dto.CouponListRequest;
import com.jo0oy.couponservice.dto.CouponResponse;
import com.jo0oy.couponservice.dto.CouponUseRequest;
import com.jo0oy.couponservice.service.v1.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/coupons")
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

    @GetMapping
    public ResponseEntity<List<CouponResponse>> getAllCoupons(@RequestBody CouponListRequest request) {
        var couponList = couponService.getCouponList(request);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(couponList);
    }
}
