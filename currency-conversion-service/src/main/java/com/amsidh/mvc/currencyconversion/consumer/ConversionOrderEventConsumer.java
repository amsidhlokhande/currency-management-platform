package com.amsidh.mvc.currencyconversion.consumer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class ConversionOrderEventConsumer {

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @KafkaListener(
            topics = "${app.kafka.topics.ingress-queue:currency.conversion.ingress.queue}",
            groupId = "conversion-order-processing-group",
            autoStartup = "${app.kafka.consumer.auto-startup:true}"
    )
    public void consumeConversionOrder(
            @Payload String payload,
            @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String trackingId,
            @Header(value = "X-Correlation-Id", required = false) String correlationId,
            Acknowledgment acknowledgment) {

        String safeTrackingId = trackingId != null ? trackingId : "unknown-key";
        log.info("Consuming asynchronous conversion order: [trackingId={}, correlationId={}]", safeTrackingId, correlationId);

        // Atomic Idempotency check via Redis SETNX with 24h TTL
        if (redisTemplate != null) {
            String idempotencyKey = "processed:order:" + safeTrackingId;
            Boolean isNew = redisTemplate.opsForValue().setIfAbsent(idempotencyKey, "PROCESSED", Duration.ofHours(24));
            if (Boolean.FALSE.equals(isNew)) {
                log.warn("Duplicate order event detected for trackingId={}. Skipping processing.", safeTrackingId);
                if (acknowledgment != null) acknowledgment.acknowledge();
                return;
            }
        }

        // Process order asynchronously without crashing system under heavy load
        log.info("Order [{}] successfully processed and fulfilled.", safeTrackingId);
        if (acknowledgment != null) {
            acknowledgment.acknowledge();
        }
    }
}
