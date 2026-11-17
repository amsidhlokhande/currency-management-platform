package com.amsidh.mvc.currencyconversion.service.impl;

import com.amsidh.mvc.currencyconversion.dto.ConversionOrderRequestDto;
import com.amsidh.mvc.currencyconversion.dto.CurrencyConversionResponseDto;
import com.amsidh.mvc.currencyconversion.entity.ConversionOrder;
import com.amsidh.mvc.currencyconversion.entity.OutboxEvent;
import com.amsidh.mvc.currencyconversion.repository.ConversionOrderRepository;
import com.amsidh.mvc.currencyconversion.repository.OutboxEventRepository;
import com.amsidh.mvc.currencyconversion.service.CurrencyConversionService;
import com.amsidh.mvc.currencyconversion.service.RateCacheService;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CurrencyConversionServiceImpl implements CurrencyConversionService {

    private final ConversionOrderRepository orderRepository;
    private final OutboxEventRepository outboxRepository;
    private final RateCacheService rateCacheService;
    private final ObjectMapper objectMapper;
    private final Environment environment;

    @Override
    @CircuitBreaker(name = "currencyExchangeService", fallbackMethod = "exchangeFallback")
    @Retry(name = "currencyExchangeService")
    @Transactional(readOnly = true)
    public CurrencyConversionResponseDto calculateConversion(String from, String to, BigDecimal quantity) {
        log.info("Calculating conversion: [{} to {}, quantity={}]", from, to, quantity);

        // Fetch rate from local CQRS in-memory cache (sub-millisecond P99!)
        BigDecimal exchangeRate = rateCacheService.getExchangeRate(from, to);
        BigDecimal totalAmount = exchangeRate.multiply(quantity).setScale(4, RoundingMode.HALF_UP);

        return CurrencyConversionResponseDto.builder()
                .orderId("SYNC-" + UUID.randomUUID())
                .from(from.toUpperCase())
                .to(to.toUpperCase())
                .quantity(quantity)
                .conversionMultiple(exchangeRate)
                .totalCalculatedAmount(totalAmount)
                .status("COMPLETED")
                .environment(getActivePort())
                .build();
    }

    public CurrencyConversionResponseDto exchangeFallback(String from, String to, BigDecimal quantity, Throwable ex) {
        log.warn("Circuit Breaker opened or service degraded: {}. Returning safe fallback rate.", ex.getMessage());
        BigDecimal defaultRate = new BigDecimal("84.5000");
        BigDecimal totalAmount = defaultRate.multiply(quantity).setScale(4, RoundingMode.HALF_UP);

        return CurrencyConversionResponseDto.builder()
                .orderId("FALLBACK-" + UUID.randomUUID())
                .from(from.toUpperCase())
                .to(to.toUpperCase())
                .quantity(quantity)
                .conversionMultiple(defaultRate)
                .totalCalculatedAmount(totalAmount)
                .status("CIRCUIT_FALLBACK_DEGRADED")
                .environment(getActivePort())
                .build();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public CurrencyConversionResponseDto createConversionOrder(ConversionOrderRequestDto request) {
        String orderId = "ORD-" + UUID.randomUUID();
        log.info("Processing conversion order with Transactional Outbox: [orderId={}, {} to {}]",
                orderId, request.getFrom(), request.getTo());

        BigDecimal exchangeRate = rateCacheService.getExchangeRate(request.getFrom(), request.getTo());
        BigDecimal totalAmount = exchangeRate.multiply(request.getQuantity()).setScale(4, RoundingMode.HALF_UP);

        // 1. Save Domain Entity
        ConversionOrder order = ConversionOrder.builder()
                .orderId(orderId)
                .customerId(request.getCustomerId() != null ? request.getCustomerId() : "ANONYMOUS")
                .fromCurrency(request.getFrom().toUpperCase())
                .toCurrency(request.getTo().toUpperCase())
                .quantity(request.getQuantity())
                .exchangeRate(exchangeRate)
                .totalAmount(totalAmount)
                .status("COMPLETED")
                .createdAt(LocalDateTime.now())
                .build();
        ConversionOrder savedOrder = orderRepository.save(order);

        // 2. Write Outbox Record in the SAME local ACID transaction (Transactional Outbox Pattern)
        try {
            String payload = objectMapper.writeValueAsString(savedOrder);
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .aggregateType("ConversionOrder")
                    .aggregateId(orderId)
                    .eventType("ConversionCompletedEvent")
                    .payload(payload)
                    .createdAt(LocalDateTime.now())
                    .status("PENDING")
                    .build();
            outboxRepository.save(outboxEvent);
            log.info("Outbox record persisted atomically for orderId: {}", orderId);
        } catch (Exception ex) {
            log.error("Failed to serialize outbox event: {}", ex.getMessage());
            throw new RuntimeException("Outbox serialization failure", ex);
        }

        return CurrencyConversionResponseDto.builder()
                .orderId(savedOrder.getOrderId())
                .from(savedOrder.getFromCurrency())
                .to(savedOrder.getToCurrency())
                .quantity(savedOrder.getQuantity())
                .conversionMultiple(savedOrder.getExchangeRate())
                .totalCalculatedAmount(savedOrder.getTotalAmount())
                .status(savedOrder.getStatus())
                .environment(getActivePort())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CurrencyConversionResponseDto getOrderStatus(String orderId) {
        ConversionOrder order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Conversion order not found: " + orderId));

        return CurrencyConversionResponseDto.builder()
                .orderId(order.getOrderId())
                .from(order.getFromCurrency())
                .to(order.getToCurrency())
                .quantity(order.getQuantity())
                .conversionMultiple(order.getExchangeRate())
                .totalCalculatedAmount(order.getTotalAmount())
                .status(order.getStatus())
                .environment(getActivePort())
                .build();
    }

    private String getActivePort() {
        String port = environment.getProperty("server.port");
        if (port == null || port.isBlank()) {
            port = "8100";
        }
        return "currency-conversion:" + port;
    }
}
