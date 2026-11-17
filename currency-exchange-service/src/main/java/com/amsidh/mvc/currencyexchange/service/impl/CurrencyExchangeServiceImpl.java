package com.amsidh.mvc.currencyexchange.service.impl;

import com.amsidh.mvc.currencyexchange.dto.CreateRateRequestDto;
import com.amsidh.mvc.currencyexchange.dto.CurrencyExchangeResponseDto;
import com.amsidh.mvc.currencyexchange.dto.RateUpdatedEvent;
import com.amsidh.mvc.currencyexchange.entity.CurrencyRateTable;
import com.amsidh.mvc.currencyexchange.exception.CurrencyNotFoundException;
import com.amsidh.mvc.currencyexchange.repository.CurrencyRateRepository;
import com.amsidh.mvc.currencyexchange.service.CurrencyExchangeService;
import com.amsidh.mvc.currencyexchange.service.RateEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CurrencyExchangeServiceImpl implements CurrencyExchangeService {

    private final CurrencyRateRepository repository;
    private final RateEventPublisher eventPublisher;
    private final Environment environment;

    @Override
    @Transactional(readOnly = true)
    public CurrencyExchangeResponseDto getExchangeRate(String from, String to) {
        String fromUpper = from.toUpperCase();
        String toUpper = to.toUpperCase();

        log.info("Fetching exchange rate for pair: [{} to {}]", fromUpper, toUpper);

        CurrencyRateTable rate = repository.findByFromCurrencyAndToCurrency(fromUpper, toUpper)
                .orElseThrow(() -> new CurrencyNotFoundException(fromUpper, toUpper));

        return mapToDto(rate);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public CurrencyExchangeResponseDto createOrUpdateExchangeRate(CreateRateRequestDto request) {
        String fromUpper = request.getFrom().toUpperCase();
        String toUpper = request.getTo().toUpperCase();

        log.info("Creating or updating exchange rate: [{} to {} = {}]", fromUpper, toUpper, request.getConversionMultiple());

        CurrencyRateTable rateEntity = repository.findByFromCurrencyAndToCurrency(fromUpper, toUpper)
                .orElseGet(() -> CurrencyRateTable.builder()
                        .fromCurrency(fromUpper)
                        .toCurrency(toUpper)
                        .createdAt(LocalDateTime.now())
                        .build());

        rateEntity.setConversionMultiple(request.getConversionMultiple());
        rateEntity.setUpdatedAt(LocalDateTime.now());
        rateEntity.setEnvironment(getActivePort());

        CurrencyRateTable saved = repository.save(rateEntity);

        // Publish event to Kafka stream (EDA)
        RateUpdatedEvent event = RateUpdatedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .from(fromUpper)
                .to(toUpper)
                .conversionMultiple(saved.getConversionMultiple())
                .timestamp(LocalDateTime.now())
                .correlationId(UUID.randomUUID().toString())
                .build();
        eventPublisher.publishRateUpdate(event);

        return mapToDto(saved);
    }

    private CurrencyExchangeResponseDto mapToDto(CurrencyRateTable entity) {
        return CurrencyExchangeResponseDto.builder()
                .id(entity.getId())
                .from(entity.getFromCurrency())
                .to(entity.getToCurrency())
                .conversionMultiple(entity.getConversionMultiple())
                .environment(getActivePort())
                .build();
    }

    private String getActivePort() {
        String port = environment.getProperty("server.port");
        if (port == null || port.isBlank()) {
            port = "8000";
        }
        return "currency-exchange:" + port;
    }
}
