package com.jo0oy.pointservice.service.v2;

import com.jo0oy.pointservice.domain.Point;
import com.jo0oy.pointservice.domain.PointBalance;
import com.jo0oy.pointservice.dto.CancelPointRequest;
import com.jo0oy.pointservice.dto.EarnPointRequest;
import com.jo0oy.pointservice.dto.UsePointRequest;
import com.jo0oy.pointservice.exception.InterruptedLockException;
import com.jo0oy.pointservice.exception.LockFailedException;
import com.jo0oy.pointservice.repository.PointBalanceRepository;
import com.jo0oy.pointservice.repository.PointRepository;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Service
public class PointRedisService {

    private final PointRepository pointRepository;
    private final PointBalanceRepository pointBalanceRepository;
    private final RedissonClient redissonClient;

    // Redis key prefix 및 설정값
    private static final String POINT_BALANCE_MAP = "point:balance";
    private static final String POINT_LOCK_PREFIX = "point:lock:";
    private static final long LOCK_WAIT_TIME = 3L;
    private static final long LOCK_LEASE_TIME = 3L;

    /**
     * 포인트 적립 처리
     * 1. 분산 락 획득
     * 2. 포인트 잔액 조회 (DB에서 조회)
     * 3. 포인트 잔액 증가
     * 4. DB 저장 및 캐시 업데이트
     * 5. 포인트 이력 저장
     */
    @Transactional
    public Point earnPoint(Long userId, EarnPointRequest request) {
        var lockKey = POINT_LOCK_PREFIX + userId;
        var lock = redissonClient.getLock(lockKey);

        try {
            // 락 시도
            var isLocked = lock.tryLock(LOCK_WAIT_TIME, LOCK_LEASE_TIME, TimeUnit.SECONDS);

            if(!isLocked) {
                // 락 획득 실패
                throw new IllegalStateException("현재 요청이 많아 처리할 수 없습니다. 잠시 후에 다시 한번 시도해주세요.");
            }

            // 현재 잔액 조회
            PointBalance pointBalance = getBalanceFromDB(userId);

            pointBalance.addBalance(request.amount());
            PointBalance savedPointBalance = pointBalanceRepository.save(pointBalance);

            // 캐시에 업데이트
            updateBalanceCache(userId, savedPointBalance.getBalance());

            // 포인트 적립 이력 저장
            Point point = Point.builder()
                .userId(userId)
                .type(Point.PointType.EARNED)
                .amount(request.amount())
                .description(request.description())
                .balanceSnapshot(savedPointBalance.getBalance())
                .pointBalance(savedPointBalance)
                .build();

            // 포인트 적립 이력 반환
            return pointRepository.save(point);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("포인트 적립 처리 중 오류가 발생했습니다.");
        } finally {
            if(lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 포인트 사용 처리
     * 1. 분산 락 획득
     * 2. 잔액 조회 (DB에서 조회)
     * 3. 잔액 체크
     * 4. 포인트 잔액 감소
     * 5. DB 저장 및 캐시 업데이트
     * 6. 포인트 사용 이력 저장
     */
    @Transactional
    public Point usePoint(Long userId, UsePointRequest request) {
        var lockKey = POINT_LOCK_PREFIX + userId;
        var lock = redissonClient.getLock(lockKey);

        try {
            // 락 시도
            boolean isLocked = lock.tryLock(LOCK_WAIT_TIME, LOCK_LEASE_TIME, TimeUnit.SECONDS);

            if(!isLocked) {
                // 락 실패
                throw new LockFailedException();
            }

            // 현재 잔액 조회
            PointBalance currentBalance = getBalanceFromDB(userId);

            // 잔액 체크
            if(currentBalance.getBalance() < request.amount()) {
                throw new IllegalStateException("포인트 잔액이 부족합니다.");
            }

            // 포인트 사용 --> 포인트 잔액 감소
            currentBalance.subtractBalance(request.amount());
            PointBalance changedBalance = pointBalanceRepository.save(currentBalance);

            // 캐시에 업데이트
            updateBalanceCache(userId, changedBalance.getBalance());

            // 포인트 사용 이력
            Point point = Point.builder()
                .userId(userId)
                .type(Point.PointType.USE)
                .amount(request.amount())
                .description(request.description())
                .balanceSnapshot(changedBalance.getBalance())
                .pointBalance(changedBalance)
                .build();

            // 포인트 사용 이력 저장 후 반환
            return pointRepository.save(point);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InterruptedLockException();
        } finally {
            if(lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 포인트 취소 처리
     * 1. 원본 포인트 이력 조회
     * 2. 취소 가능 여부 확인
     * 3. 분산 락 획득
     * 4. 포인트 잔액 원복 (적립 취소는 차감, 사용 취소는 증가)
     * 5. DB 저장 및 캐시 업데이트
     * 6. 취소 이력 저장
     */
    @Transactional
    public Point cancelPoint(CancelPointRequest request) {
        // 원본 포인트 이력 조회
        var targetPoint = pointRepository.findById(request.pointId())
            .orElseThrow(() -> new RuntimeException("포인트 사용 이력이 존재하지 않습니다."));

        // 취소 가능 여부 확인
        if (targetPoint.getType() == Point.PointType.CANCEL) {
            throw new IllegalStateException("이미 취소 처리된 이력입니다.");
        }

        var userId = targetPoint.getUserId();
        var amount = targetPoint.getAmount();

        // 분산 락 획득
        var lockKey = POINT_LOCK_PREFIX + userId;
        var lock = redissonClient.getLock(lockKey);

        try {
            // 락 시도
            boolean isLocked = lock.tryLock(LOCK_WAIT_TIME, LOCK_LEASE_TIME, TimeUnit.SECONDS);

            // 락 실패
            if(!isLocked) {
                throw new LockFailedException();
            }

            // 포인트 잔액 원상 복구
            PointBalance pointBalance = targetPoint.getPointBalance();
            if(targetPoint.getType() == Point.PointType.EARNED) {
                pointBalance.subtractBalance(amount);
            } else{
                pointBalance.addBalance(amount);
            }

            PointBalance savedBalance = pointBalanceRepository.save(pointBalance);

            // 캐시에 업데이트
            updateBalanceCache(userId, savedBalance.getBalance());

            // 포인트 취소 이력 생성
            Point cancelPoint = Point.builder()
                .userId(userId)
                .type(Point.PointType.CANCEL)
                .amount(amount)
                .description(request.description())
                .balanceSnapshot(savedBalance.getBalance())
                .pointBalance(savedBalance)
                .build();

            // 포인트 취소 이력 저장 후 반환
            return pointRepository.save(cancelPoint);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new InterruptedLockException();
        } finally {
            if(lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    // 포인트 잔액 조회
    @Transactional(readOnly = true)
    public Long getBalance(Long userId) {
        // 캐시에서 조회
        Long balance = getBalanceFromCache(userId);

        if (balance != null) {
            return balance;
        }

        // 캐시에 없으면 DB에서 조회 후 캐시에 업데이트
        PointBalance pointBalance = getBalanceFromDB(userId);
        updateBalanceCache(userId, pointBalance.getBalance());

        return pointBalance.getBalance();
    }

    private void updateBalanceCache(Long userId, Long balance) {
        RMap<String, Long> map = redissonClient.getMap(POINT_BALANCE_MAP);
        map.fastPut(String.valueOf(userId), balance);
    }


    private PointBalance getBalanceFromDB(Long userId) {
        return pointBalanceRepository.findByUserId(userId)
            .orElseGet(() -> PointBalance.builder()
                .balance(0L)
                .userId(userId)
                .build()
            );
    }

    private Long getBalanceFromCache(Long userId) {
        RMap<String, Long> map = redissonClient.getMap(POINT_BALANCE_MAP);
        return map.get(String.valueOf(userId));
    }
}
