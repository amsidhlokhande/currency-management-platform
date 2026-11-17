package com.amsidh.mvc.currencyconversion.service;

import com.amsidh.mvc.currencyconversion.entity.OutboxEvent;
import com.amsidh.mvc.currencyconversion.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxEventPublisher {

    private final OutboxEventRepository outboxRepository;

    @Autowired(required = false)
    private KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.topics.conversion-orders:currency.conversion.orders}")
    private String ordersTopic;

    // Asynchronously stream outbox events every 2 seconds
    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:2000}")
    @Transactional
    public void publishPendingOutboxEvents() {
        if (kafkaTemplate == null) {
            return;
        }

        List<OutboxEvent> pendingEvents = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc("PENDING");
        if (pendingEvents.isEmpty()) {
            return;
        }

        for (OutboxEvent event : pendingEvents) {
            try {
                kafkaTemplate.send(ordersTopic, event.getAggregateId(), event.getPayload());
                event.setStatus("PUBLISHED");
                outboxRepository.save(event);
                log.info("Outbox event published to Kafka [topic={}, orderId={}]", ordersTopic, event.getAggregateId());
            } catch (Exception ex) {
                log.warn("Failed publishing outbox event id={}: {}", event.getId(), ex.getMessage());
                event.setStatus("FAILED");
                outboxRepository.save(event);
            }
        }
    }
}
