package com.amsidh.mvc.currencyconversion.controller;

import com.amsidh.mvc.currencyconversion.dto.ApiResponse;
import com.amsidh.mvc.currencyconversion.dto.ConversionOrderRequestDto;
import com.amsidh.mvc.currencyconversion.dto.CurrencyConversionResponseDto;
import com.amsidh.mvc.currencyconversion.service.CurrencyConversionService;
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

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/currency-conversion")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Currency Conversion API", description = "High-throughput conversion computations and Transactional Outbox order orchestration")
public class CurrencyConversionController {

    private final CurrencyConversionService conversionService;

    @GetMapping("/{from}/{to}/{quantity}")
    @Operation(summary = "Calculate conversion amount", description = "Performs instant calculation using in-memory CQRS cache and Resilience4j circuit breaking")
    public ResponseEntity<ApiResponse<CurrencyConversionResponseDto>> calculateConversion(
            @Parameter(description = "Source ISO Currency Code", example = "USD")
            @PathVariable("from") String from,
            @Parameter(description = "Target ISO Currency Code", example = "INR")
            @PathVariable("to") String to,
            @Parameter(description = "Quantity of currency to convert", example = "100.00")
            @PathVariable("quantity") BigDecimal quantity) {

        log.info("REST Request: GET /api/v1/currency-conversion/{}/{}/{}", from, to, quantity);
        CurrencyConversionResponseDto response = conversionService.calculateConversion(from, to, quantity);
        String correlationId = MDC.get("correlationId");

        return ResponseEntity.ok(ApiResponse.success(response, "Currency conversion computed successfully", correlationId));
    }

    @PostMapping("/orders")
    @Operation(summary = "Create conversion order", description = "Persists order and outbox record atomically in ACID transaction for event streaming")
    public ResponseEntity<ApiResponse<CurrencyConversionResponseDto>> createConversionOrder(
            @Valid @RequestBody ConversionOrderRequestDto request) {

        log.info("REST Request: POST /api/v1/currency-conversion/orders for {} to {}", request.getFrom(), request.getTo());
        CurrencyConversionResponseDto response = conversionService.createConversionOrder(request);
        String correlationId = MDC.get("correlationId");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Conversion order created and outbox event registered", correlationId));
    }

    @GetMapping("/orders/status/{orderId}")
    @Operation(summary = "Check conversion order status", description = "Retrieves order details by tracking orderId")
    public ResponseEntity<ApiResponse<CurrencyConversionResponseDto>> getOrderStatus(
            @PathVariable("orderId") String orderId) {

        CurrencyConversionResponseDto response = conversionService.getOrderStatus(orderId);
        String correlationId = MDC.get("correlationId");

        return ResponseEntity.ok(ApiResponse.success(response, "Order details retrieved", correlationId));
    }
}
