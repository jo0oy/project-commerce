package com.jo0oy.couponservice.service.v2;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jo0oy.couponservice.domain.CouponPolicy;
import com.jo0oy.couponservice.dto.CouponPolicyRegisterRequest;
import com.jo0oy.couponservice.dto.CouponPolicyResponse;
import com.jo0oy.couponservice.exception.CouponPolicyNotFoundException;
import com.jo0oy.couponservice.repository.CouponPolicyRepository;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service("couponPolicyServiceV2")
public class CouponPolicyService {

    private final CouponPolicyRepository couponPolicyRepository;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    private static final String COUPON_POLICY_KEY = "coupon:policy:";
    private static final String COUPON_QUANTITY_KEY = "coupon:quantity:";

    public CouponPolicyService(CouponPolicyRepository couponPolicyRepository,
                               RedissonClient redissonClient,
                               ObjectMapper objectMapper) {
        this.couponPolicyRepository = couponPolicyRepository;
        this.redissonClient = redissonClient;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public CouponPolicy registerCouponPolicy(CouponPolicyRegisterRequest request) throws JsonProcessingException {
        var couponPolicy = request.toEntity();
        var savedPolicy = couponPolicyRepository.save(couponPolicy);

        // Redis에 초기 수량 설정
        var quantityKey = COUPON_QUANTITY_KEY + savedPolicy.getId();
        RAtomicLong atomicQuantity = redissonClient.getAtomicLong(quantityKey);
        atomicQuantity.set(savedPolicy.getTotalQuantity());

        // Redis에 쿠폰 정책 저장
        var policyKey = COUPON_POLICY_KEY + savedPolicy.getId();
        var policyJsonString = objectMapper.writeValueAsString(CouponPolicyResponse.from(savedPolicy));
        RBucket<Object> policyBucket = redissonClient.getBucket(policyKey);
        policyBucket.set(policyJsonString);

        return savedPolicy;
    }

    @Transactional(readOnly = true)
    public CouponPolicy getCouponPolicyById(Long couponPolicyId) {
        var policyKey = COUPON_POLICY_KEY + couponPolicyId;
        RBucket<String> bucket = redissonClient.getBucket(policyKey);
        String policyJsonString = bucket.get();

        if(policyJsonString != null) {
            try {
                return objectMapper.readValue(policyJsonString, CouponPolicy.class);
            } catch (JsonProcessingException e) {
                log.error("쿠폰 정책 정보를 JSON으로 파싱하는 중 오류가 발생했습니다.", e);
            }
        }

        var policyEntity = couponPolicyRepository.findById(couponPolicyId)
            .orElseThrow(CouponPolicyNotFoundException::new);

        // Redis에 없는 쿠폰 정책 정보 저장
        try {
            var policyJson = objectMapper.writeValueAsString(policyEntity);
            bucket.set(policyJson);
        } catch (JsonProcessingException e) {
            log.error("쿠폰 정책 정보를 JSON으로 파싱하는 중 오류가 발생했습니다.", e);
        }

        return policyEntity;
    }

    @Transactional(readOnly = true)
    public List<CouponPolicy> getCouponPolicyList() {
        return couponPolicyRepository.findAll();
    }
}
