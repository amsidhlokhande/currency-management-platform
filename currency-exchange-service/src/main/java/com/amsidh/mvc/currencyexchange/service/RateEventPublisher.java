package com.amsidh.mvc.currencyexchange.service;

import com.amsidh.mvc.currencyexchange.dto.RateUpdatedEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateEventPublisher {

    @Autowired(required = false)
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topics.rate-stream:currency.rates.stream}")
    private String rateStreamTopic;

    public void publishRateUpdate(RateUpdatedEvent event) {
        String key = event.getFrom() + ":" + event.getTo();
        try {
            String payload = objectMapper.writeValueAsString(event);
            if (kafkaTemplate != null) {
                kafkaTemplate.send(rateStreamTopic, key, payload);
                log.info("Published RateUpdatedEvent to Kafka [topic={}, key={}, rate={}]",
                        rateStreamTopic, key, event.getConversionMultiple());
            } else {
                log.info("KafkaTemplate unavailable. Broadcast skipped locally [key={}, rate={}]", key, event.getConversionMultiple());
            }
        } catch (Exception ex) {
            log.warn("Failed to publish RateUpdatedEvent to Kafka: {}", ex.getMessage());
        }
    }
}
