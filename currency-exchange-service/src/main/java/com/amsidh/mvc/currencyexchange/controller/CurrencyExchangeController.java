package com.amsidh.mvc.currencyexchange.controller;

import com.amsidh.mvc.currencyexchange.dto.ApiResponse;
import com.amsidh.mvc.currencyexchange.dto.CreateRateRequestDto;
import com.amsidh.mvc.currencyexchange.dto.CurrencyExchangeResponseDto;
import com.amsidh.mvc.currencyexchange.service.CurrencyExchangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/currency-exchange")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Currency Exchange API", description = "Authoritative exchange rates and rate event publishing")
public class CurrencyExchangeController {

    private final CurrencyExchangeService currencyExchangeService;

    @GetMapping("/{from}/{to}")
    @Operation(summary = "Get exchange rate for currency pair", description = "Returns the real-time conversion multiple for the given ISO currency pair")
    public ResponseEntity<ApiResponse<CurrencyExchangeResponseDto>> getExchangeRate(
            @Parameter(description = "Source ISO 4217 Currency Code (e.g. USD)", example = "USD")
            @PathVariable("from") String from,
            @Parameter(description = "Target ISO 4217 Currency Code (e.g. INR)", example = "INR")
            @PathVariable("to") String to) {

        log.info("REST Request: GET /api/v1/currency-exchange/{}/{}", from, to);
        CurrencyExchangeResponseDto response = currencyExchangeService.getExchangeRate(from, to);
        String correlationId = MDC.get("correlationId");

        return ResponseEntity.ok(ApiResponse.success(response, "Exchange rate retrieved successfully", correlationId));
    }

    @PostMapping("/rates")
    @Operation(summary = "Create or update exchange rate", description = "Updates exchange rate and broadcasts RateUpdatedEvent via Kafka")
    public ResponseEntity<ApiResponse<CurrencyExchangeResponseDto>> createOrUpdateRate(
            @Valid @RequestBody CreateRateRequestDto request) {

        log.info("REST Request: POST /api/v1/currency-exchange/rates for {} to {}", request.getFrom(), request.getTo());
        CurrencyExchangeResponseDto response = currencyExchangeService.createOrUpdateExchangeRate(request);
        String correlationId = MDC.get("correlationId");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Exchange rate created/updated and event broadcasted", correlationId));
    }
}
