package com.jo0oy.couponservice.service.v2;

import com.jo0oy.couponservice.config.UserIdInterceptor;
import com.jo0oy.couponservice.domain.Coupon;
import com.jo0oy.couponservice.dto.CouponIssueRequest;
import com.jo0oy.couponservice.exception.CouponIssueException;
import com.jo0oy.couponservice.repository.CouponRepository;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class CouponRedisService {

    private final CouponRepository couponRepository;
    private final CouponPolicyService couponPolicyService;
    private final RedissonClient redissonClient;

    private static final String COUPON_QUANTITY_KEY = "coupon:quantity:";
    private static final String COUPON_LOCK_KEY = "coupon:lock:";
    private static final long LOCK_WAIT_TIME = 3;
    private static final long LOCK_LEASE_TIME = 5;

    public CouponRedisService(CouponRepository couponRepository,
                              CouponPolicyService couponPolicyService,
                              RedissonClient redissonClient) {
        this.couponRepository = couponRepository;
        this.couponPolicyService = couponPolicyService;
        this.redissonClient = redissonClient;
    }

    @Transactional
    public Coupon issueCoupon(CouponIssueRequest request) {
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

            // 쿠폰 발급
            return couponRepository.save(
                Coupon.builder()
                    .couponCode(generateCouponCode())
                    .userId(UserIdInterceptor.getCurrentUserId())
                    .couponPolicy(couponPolicy)
                    .build()
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CouponIssueException("쿠폰 발급 중 오류가 발생했습니다.");
        } finally {
            if(lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private String generateCouponCode() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
