package com.amsidh.mvc.currencyexchange.service;

import com.amsidh.mvc.currencyexchange.dto.CurrencyExchangeResponseDto;
import com.amsidh.mvc.currencyexchange.entity.CurrencyRateTable;
import com.amsidh.mvc.currencyexchange.exception.CurrencyNotFoundException;
import com.amsidh.mvc.currencyexchange.repository.CurrencyRateRepository;
import com.amsidh.mvc.currencyexchange.service.impl.CurrencyExchangeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.env.Environment;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CurrencyExchangeServiceTest {

    @Mock
    private CurrencyRateRepository repository;

    @Mock
    private RateEventPublisher eventPublisher;

    @Mock
    private Environment environment;

    @InjectMocks
    private CurrencyExchangeServiceImpl service;

    @Test
    @DisplayName("Should return CurrencyExchangeResponseDto when rate exists")
    void shouldReturnDtoWhenRateExists() {
        CurrencyRateTable entity = CurrencyRateTable.builder()
                .id(1L)
                .fromCurrency("USD")
                .toCurrency("INR")
                .conversionMultiple(new BigDecimal("84.5000"))
                .build();

        when(repository.findByFromCurrencyAndToCurrency("USD", "INR")).thenReturn(Optional.of(entity));
        when(environment.getProperty("server.port")).thenReturn("8000");

        CurrencyExchangeResponseDto result = service.getExchangeRate("USD", "INR");

        assertThat(result.getFrom()).isEqualTo("USD");
        assertThat(result.getTo()).isEqualTo("INR");
        assertThat(result.getConversionMultiple()).isEqualByComparingTo("84.5000");
    }

    @Test
    @DisplayName("Should throw CurrencyNotFoundException when pair not in DB")
    void shouldThrowExceptionWhenRateMissing() {
        when(repository.findByFromCurrencyAndToCurrency("USD", "XYZ")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getExchangeRate("USD", "XYZ"))
                .isInstanceOf(CurrencyNotFoundException.class);
    }
}
