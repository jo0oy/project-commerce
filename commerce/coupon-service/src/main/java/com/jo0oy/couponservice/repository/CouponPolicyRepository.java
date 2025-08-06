package com.jo0oy.couponservice.repository;

import com.jo0oy.couponservice.domain.CouponPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponPolicyRepository extends JpaRepository<CouponPolicy, Long> {
}
