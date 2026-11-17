package com.amsidh.mvc.currencyconversion.consumer;

import com.amsidh.mvc.currencyconversion.dto.RateUpdatedEvent;
import com.amsidh.mvc.currencyconversion.service.RateCacheService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RateStreamConsumer {

    private final RateCacheService rateCacheService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${app.kafka.topics.rate-stream:currency.rates.stream}",
            groupId = "currency-conversion-rate-sync-group",
            autoStartup = "${app.kafka.consumer.auto-startup:true}"
    )
    public void onRateUpdated(@Payload String payload) {
        try {
            RateUpdatedEvent event = objectMapper.readValue(payload, RateUpdatedEvent.class);
            log.info("Received RateUpdatedEvent from Kafka: [{} to {} = {}]",
                    event.getFrom(), event.getTo(), event.getConversionMultiple());
            rateCacheService.updateRate(event.getFrom(), event.getTo(), event.getConversionMultiple());
        } catch (Exception ex) {
            log.warn("Failed deserializing RateUpdatedEvent: {}", ex.getMessage());
        }
    }
}
