package com.jo0oy.couponservice.service.v1;

import com.jo0oy.couponservice.config.UserIdInterceptor;
import com.jo0oy.couponservice.domain.Coupon;
import com.jo0oy.couponservice.domain.CouponPolicy;
import com.jo0oy.couponservice.dto.CouponIssueRequest;
import com.jo0oy.couponservice.dto.CouponListRequest;
import com.jo0oy.couponservice.dto.CouponResponse;
import com.jo0oy.couponservice.exception.CouponIssueException;
import com.jo0oy.couponservice.exception.CouponNotFoundException;
import com.jo0oy.couponservice.exception.CouponPolicyNotFoundException;
import com.jo0oy.couponservice.repository.CouponPolicyRepository;
import com.jo0oy.couponservice.repository.CouponRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CouponService {

    private final CouponRepository couponRepository;
    private final CouponPolicyRepository couponPolicyRepository;

    public CouponService(CouponRepository couponRepository,
                         CouponPolicyRepository couponPolicyRepository) {
        this.couponRepository = couponRepository;
        this.couponPolicyRepository = couponPolicyRepository;
    }

    @Transactional
    public Coupon issueCoupon(CouponIssueRequest request) {
        var couponPolicy = couponPolicyRepository.findById(request.couponPolicyId())
            .orElseThrow(CouponPolicyNotFoundException::new);

        checkCouponIssuePeriod(couponPolicy);
        checkRemainingCouponQuantity(couponPolicy);

        var coupon = Coupon.builder()
            .couponPolicy(couponPolicy)
            .couponCode(generateCouponCode())
            .userId(UserIdInterceptor.getCurrentUserId())
            .build();

        return couponRepository.save(coupon);
    }

    @Transactional
    public void useCoupon(Long couponId, Long orderId) {
        var currentUserId = UserIdInterceptor.getCurrentUserId();
        var coupon = couponRepository.findByIdAndUserId(couponId, currentUserId)
            .orElseThrow(CouponNotFoundException::new);

        coupon.use(orderId);
    }

    @Transactional
    public void cancelCoupon(Long couponId) {
        var currentUserId = UserIdInterceptor.getCurrentUserId();

        var coupon = couponRepository.findByIdAndUserId(couponId, currentUserId)
            .orElseThrow(CouponNotFoundException::new);

        coupon.cancel();
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> getCouponList(CouponListRequest request) {
        var currentUserId = UserIdInterceptor.getCurrentUserId();

        return couponRepository.findByUserIdAndStatusOrderByCreatedAtDesc(
                currentUserId,
                request.status(),
                PageRequest.of(
                    request.page() != null ? request.page() : 0,
                    request.size() != null ? request.size() : 10
                )
            )
            .stream()
            .map(CouponResponse::from)
            .collect(Collectors.toList());
    }

    private String generateCouponCode() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private void checkRemainingCouponQuantity(CouponPolicy couponPolicy) {
        long issuedCouponCount = couponRepository.countByCouponPolicyId(couponPolicy.getId());

        if (issuedCouponCount >= couponPolicy.getTotalQuantity()) {
            throw new CouponIssueException("쿠폰이 모두 소진되었습니다.");
        }
    }

    private void checkCouponIssuePeriod(CouponPolicy couponPolicy) {
        var now = LocalDateTime.now();

        if (now.isBefore(couponPolicy.getStartTime()) || now.isAfter(couponPolicy.getEndTime())) {
            throw new CouponIssueException("쿠폰 발급 기간이 아닙니다.");
        }
    }
}
