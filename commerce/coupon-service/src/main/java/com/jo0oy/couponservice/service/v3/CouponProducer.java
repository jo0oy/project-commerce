package com.jo0oy.couponservice.service.v3;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class CouponProducer {

    private static final String TOPIC = "coupon-issue-request";
    private final KafkaTemplate<String, String> kafkaTemplate;


    public void sendCouponIssueRequest(String message) {
        kafkaTemplate.send(TOPIC, message)
            .whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Sent message=[{}] with offset=[{}]", message, result.getRecordMetadata().offset());
                } else {
                    log.error("Unable to send message=[{}] due to : {}", message, ex.getMessage());
                }
            });
    }
}
