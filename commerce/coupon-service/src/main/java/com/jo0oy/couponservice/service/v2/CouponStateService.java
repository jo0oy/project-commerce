package com.jo0oy.couponservice.service.v2;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jo0oy.couponservice.domain.Coupon;
import com.jo0oy.couponservice.dto.CouponResponse;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CouponStateService {

    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    private static final String COUPON_STATE_KEY = "coupon:state:";

    public CouponStateService(RedissonClient redissonClient, ObjectMapper objectMapper) {
        this.redissonClient = redissonClient;
        this.objectMapper = objectMapper;
    }

    public void updateCouponState(Coupon coupon) {
        var stateKey = COUPON_STATE_KEY + coupon.getId();

        try {
            String couponJsonString = objectMapper.writeValueAsString(CouponResponse.from(coupon));
            RBucket<String> bucket = redissonClient.getBucket(stateKey);
            bucket.set(couponJsonString);

            log.info("Coupon state updated: {}", coupon.getId());

        } catch (Exception e) {
            log.error("Error updating coupon state: {}", e.getMessage(), e);
            throw new RuntimeException("쿠폰 상태 업데이트 중 오류가 발생했습니다.", e);
        }
    }

    public CouponResponse getCouponState(Long couponId) {
        var stateKey = COUPON_STATE_KEY + couponId;

        try {
            RBucket<String> bucket = redissonClient.getBucket(stateKey);
            String couponJsonString = bucket.get();

            if (couponJsonString == null) {
                return null;
            }

            return objectMapper.readValue(couponJsonString, CouponResponse.class);
        } catch (Exception e) {
            log.error("Error finding coupon state: {}", e.getMessage(), e);
            throw new RuntimeException("쿠폰 상태 조회 중 오류가 발생했습니다.", e);
        }
    }
}
