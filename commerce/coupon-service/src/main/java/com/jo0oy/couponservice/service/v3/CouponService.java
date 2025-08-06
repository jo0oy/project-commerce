package com.jo0oy.couponservice.service.v3;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jo0oy.couponservice.config.UserIdInterceptor;
import com.jo0oy.couponservice.domain.Coupon;
import com.jo0oy.couponservice.dto.CouponIssueRequest;
import com.jo0oy.couponservice.dto.CouponIssueRequestMessage;
import com.jo0oy.couponservice.dto.CouponResponse;
import com.jo0oy.couponservice.exception.CouponIssueException;
import com.jo0oy.couponservice.exception.CouponNotFoundException;
import com.jo0oy.couponservice.repository.CouponRepository;
import com.jo0oy.couponservice.service.v2.CouponPolicyService;
import com.jo0oy.couponservice.service.v2.CouponStateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@RequiredArgsConstructor
@Service("couponServiceV3")
public class CouponService {

    private static final String COUPON_QUANTITY_KEY = "coupon:quantity:";
    private static final String COUPON_LOCK_KEY = "coupon:lock:";
    private static final long LOCK_WAIT_TIME = 3L;
    private static final long LOCK_LEASE_TIME = 5L;

    private final CouponRepository couponRepository;
    private final RedissonClient redissonClient;
    private final CouponStateService couponStateService;
    private final CouponPolicyService couponPolicyService;
    private final CouponProducer couponProducer;
    private final ObjectMapper objectMapper;


    @Transactional(readOnly = true)
    public void requestCouponIssue(CouponIssueRequest request) {
        // 쿠폰 발행 과정
        var quantityKey = COUPON_QUANTITY_KEY + request.couponPolicyId();
        var lockKey = COUPON_LOCK_KEY + request.couponPolicyId();

        // redisson lock
        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean isLocked = lock.tryLock(LOCK_WAIT_TIME, LOCK_LEASE_TIME, TimeUnit.SECONDS);

            if (!isLocked) {
                throw new CouponIssueException("쿠폰 발행 요청량이 많아 처리할 수 없습니다. 잠시 후에 다시 시도해주세요.");
            }

            var couponPolicy = couponPolicyService.getCouponPolicyById(request.couponPolicyId());

            // 쿠폰 발급 기간 체크
            LocalDateTime now = LocalDateTime.now();
            if(now.isBefore(couponPolicy.getStartTime()) || now.isAfter(couponPolicy.getEndTime())) {
                throw new CouponIssueException("쿠폰 발급 기간이 아닙니다.");
            }

            // 수량 체크 및 감소
            RAtomicLong atomicQuantity = redissonClient.getAtomicLong(quantityKey);
            long remainingQuantity = atomicQuantity.decrementAndGet();

            if(remainingQuantity < 0) {
                atomicQuantity.incrementAndGet();
                throw new CouponIssueException("쿠폰이 모두 소진되었습니다.");
            }

            var issueRequestMessage = objectMapper.writeValueAsString(
                CouponIssueRequestMessage.builder()
                    .userId(UserIdInterceptor.getCurrentUserId())
                    .policyId(request.couponPolicyId())
                    .build()
            );

            // Kafka로 쿠폰 발급 요청 전송
            couponProducer.sendCouponIssueRequest(issueRequestMessage);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CouponIssueException("쿠폰 발급 중 오류가 발생했습니다.");
        } catch (JsonProcessingException e) {
            log.error("JSON으로 파싱하는 중 오류가 발생했습니다.", e);
            throw new RuntimeException(e);
        } finally {
            if(lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Transactional
    public Coupon issueCoupon(Long userId, Long policyId) {
        try {
            var couponPolicy = couponPolicyService.getCouponPolicyById(policyId);

            var coupon = Coupon.builder()
                .userId(userId)
                .couponPolicy(couponPolicy)
                .couponCode(generateCouponCode())
                .build();

            log.info("Coupon issued successfully: policyId={}, userId={}", policyId, userId);

            return couponRepository.save(coupon);

        } catch (Exception e) {
            log.error("Failed to issue coupon: {}", e.getMessage());
            throw new CouponIssueException("쿠폰 발행에 오류가 발생했습니다. " + e.getMessage());
        }
    }

    @Transactional
    public CouponResponse useCoupon(Long couponId, Long orderId) {
        var coupon = couponRepository.findByIdWithLock(couponId)
            .orElseThrow(CouponNotFoundException::new);

        coupon.use(orderId);
        couponStateService.updateCouponState(coupon);

        return CouponResponse.from(coupon);
    }

    @Transactional
    public CouponResponse cancelCoupon(Long couponId) {
        var coupon = couponRepository.findByIdWithLock(couponId)
            .orElseThrow(CouponNotFoundException::new);

        coupon.cancel();
        couponStateService.updateCouponState(coupon);

        return CouponResponse.from(coupon);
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

    private String generateCouponCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
}
