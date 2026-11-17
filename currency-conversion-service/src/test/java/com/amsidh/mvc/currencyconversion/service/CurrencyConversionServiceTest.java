package com.amsidh.mvc.currencyconversion.service;

import com.amsidh.mvc.currencyconversion.dto.ConversionOrderRequestDto;
import com.amsidh.mvc.currencyconversion.dto.CurrencyConversionResponseDto;
import com.amsidh.mvc.currencyconversion.entity.ConversionOrder;
import com.amsidh.mvc.currencyconversion.repository.ConversionOrderRepository;
import com.amsidh.mvc.currencyconversion.repository.OutboxEventRepository;
import com.amsidh.mvc.currencyconversion.service.impl.CurrencyConversionServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrencyConversionServiceTest {

    @Mock
    private ConversionOrderRepository orderRepository;

    @Mock
    private OutboxEventRepository outboxRepository;

    @Mock
    private RateCacheService rateCacheService;

    @Mock
    private Environment environment;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @InjectMocks
    private CurrencyConversionServiceImpl service;

    @Test
    @DisplayName("Should calculate conversion synchronously using local rate cache")
    void shouldCalculateConversion() {
        when(rateCacheService.getExchangeRate("USD", "INR")).thenReturn(new BigDecimal("84.5000"));
        when(environment.getProperty("server.port")).thenReturn("8100");

        CurrencyConversionResponseDto result = service.calculateConversion("USD", "INR", new BigDecimal("10.00"));

        assertThat(result.getFrom()).isEqualTo("USD");
        assertThat(result.getTo()).isEqualTo("INR");
        assertThat(result.getQuantity()).isEqualByComparingTo("10.00");
        assertThat(result.getConversionMultiple()).isEqualByComparingTo("84.5000");
        assertThat(result.getTotalCalculatedAmount()).isEqualByComparingTo("845.0000");
    }

    @Test
    @DisplayName("Should create conversion order and persist outbox event atomically")
    void shouldCreateConversionOrderWithOutbox() {
        when(rateCacheService.getExchangeRate("USD", "INR")).thenReturn(new BigDecimal("84.5000"));
        when(environment.getProperty("server.port")).thenReturn("8100");
        when(orderRepository.save(any(ConversionOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ConversionOrderRequestDto request = ConversionOrderRequestDto.builder()
                .customerId("CUST-101")
                .from("USD")
                .to("INR")
                .quantity(new BigDecimal("50.00"))
                .build();

        CurrencyConversionResponseDto result = service.createConversionOrder(request);

        assertThat(result.getFrom()).isEqualTo("USD");
        assertThat(result.getTo()).isEqualTo("INR");
        assertThat(result.getTotalCalculatedAmount()).isEqualByComparingTo("4225.0000");

        // Verify outbox persistence
        verify(outboxRepository).save(any());
    }
}
