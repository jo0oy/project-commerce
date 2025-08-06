package com.jo0oy.couponservice.service.v1;

import com.jo0oy.couponservice.domain.CouponPolicy;
import com.jo0oy.couponservice.dto.CouponPolicyRegisterRequest;
import com.jo0oy.couponservice.exception.CouponPolicyNotFoundException;
import com.jo0oy.couponservice.repository.CouponPolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CouponPolicyService {

    private final CouponPolicyRepository couponPolicyRepository;

    public CouponPolicyService(CouponPolicyRepository couponPolicyRepository) {
        this.couponPolicyRepository = couponPolicyRepository;
    }

    // 쿠폰 정책 등록
    @Transactional
    public CouponPolicy registerCouponPolicy(CouponPolicyRegisterRequest request) {
        var couponPolicy = request.toEntity();

        return couponPolicyRepository.save(couponPolicy);
    }

    // 쿠폰 정책 조회
    @Transactional(readOnly = true)
    public CouponPolicy getCouponPolicyById(Long couponPolicyId) {
        return couponPolicyRepository.findById(couponPolicyId)
            .orElseThrow(CouponPolicyNotFoundException::new);
    }

    // 전체 쿠폰 정책 리스트 조회
    @Transactional(readOnly = true)
    public List<CouponPolicy> getCouponPolicyList() {
        return couponPolicyRepository.findAll();
    }

}
