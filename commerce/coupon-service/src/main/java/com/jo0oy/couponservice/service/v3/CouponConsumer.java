package com.jo0oy.couponservice.service.v3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jo0oy.couponservice.dto.CouponIssueRequestMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CouponConsumer {

    private final CouponService couponService;
    private final ObjectMapper objectMapper;

    public CouponConsumer(CouponService couponService,
                          ObjectMapper objectMapper) {
        this.couponService = couponService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "coupon-issue-request", groupId = "coupon-service", containerFactory = "kafkaListenerContainerFactory")
    public void consumeCouponIssueRequest(String message) {
        try {
            log.info("Received coupon issue request: {}", message);

            var requestMessage = objectMapper.readValue(message, CouponIssueRequestMessage.class);
            couponService.issueCoupon(requestMessage.userId(), requestMessage.policyId());

        } catch (Exception e) {
            log.error("Failed to process coupon issue request: {}", e.getMessage(), e);
        }
    }
}
