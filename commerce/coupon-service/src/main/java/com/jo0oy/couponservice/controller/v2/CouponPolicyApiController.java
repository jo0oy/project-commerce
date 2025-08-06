package com.jo0oy.couponservice.controller.v2;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.jo0oy.couponservice.dto.CouponPolicyRegisterRequest;
import com.jo0oy.couponservice.dto.CouponPolicyResponse;
import com.jo0oy.couponservice.service.v2.CouponPolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("couponPolicyControllerV2")
@RequiredArgsConstructor
@RequestMapping("/api/v2/coupon-policies")
public class CouponPolicyApiController {

    private final CouponPolicyService couponPolicyService;

    @PostMapping
    public ResponseEntity<CouponPolicyResponse> registerCouponPolicy(@RequestBody CouponPolicyRegisterRequest request) throws JsonProcessingException {
        var couponPolicy = couponPolicyService.registerCouponPolicy(request);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                CouponPolicyResponse.from(couponPolicy)
            );
    }

    @GetMapping("/{couponPolicyId}")
    public ResponseEntity<CouponPolicyResponse> getCouponPolicy(@PathVariable("couponPolicyId") Long couponPolicyId) {
        var couponPolicy = couponPolicyService.getCouponPolicyById(couponPolicyId);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                CouponPolicyResponse.from(couponPolicy)
            );
    }

    @GetMapping
    public ResponseEntity<List<CouponPolicyResponse>> getAllCouponPolicies() {

        var couponPolicyList = couponPolicyService.getCouponPolicyList()
            .stream()
            .map(CouponPolicyResponse::from)
            .toList();

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                couponPolicyList
            );
    }
}
