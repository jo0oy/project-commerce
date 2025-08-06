package com.jo0oy.couponservice.service.v2;

import com.jo0oy.couponservice.domain.Coupon;
import com.jo0oy.couponservice.dto.CouponIssueRequest;
import com.jo0oy.couponservice.dto.CouponResponse;
import com.jo0oy.couponservice.exception.CouponNotFoundException;
import com.jo0oy.couponservice.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service("couponServiceV2")
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponRedisService couponRedisService;
    private final CouponStateService couponStateService;


    @Transactional
    public Coupon issueCoupon(CouponIssueRequest request) {
        var coupon = couponRedisService.issueCoupon(request);
        couponStateService.updateCouponState(coupon);

        return coupon;
    }

    @Transactional
    public Coupon useCoupon(Long couponId, Long orderId) {
        var coupon = couponRepository.findByIdWithLock(couponId)
            .orElseThrow(CouponNotFoundException::new);

        coupon.use(orderId);
        couponStateService.updateCouponState(coupon);

        return coupon;
    }

    @Transactional
    public Coupon cancelCoupon(Long couponId) {
        var coupon = couponRepository.findByIdWithLock(couponId)
            .orElseThrow(CouponNotFoundException::new);

        coupon.cancel();
        couponStateService.updateCouponState(coupon);

        return coupon;
    }

    @Transactional(readOnly = true)
    public CouponResponse getCouponById(Long couponId) {
        var couponState = couponStateService.getCouponState(couponId);

        if (couponState != null) {
            return couponState;
        }

        var coupon = couponRepository.findById(couponId)
            .orElseThrow(CouponNotFoundException::new);
        couponStateService.updateCouponState(coupon);

        return CouponResponse.from(coupon);
    }
}
