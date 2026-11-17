package com.amsidh.mvc.currencyconversion.controller;

import com.amsidh.mvc.currencyconversion.dto.CurrencyConversionResponseDto;
import com.amsidh.mvc.currencyconversion.exception.GlobalExceptionHandler;
import com.amsidh.mvc.currencyconversion.service.CurrencyConversionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CurrencyConversionController.class)
@Import(GlobalExceptionHandler.class)
class CurrencyConversionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CurrencyConversionService conversionService;

    @Test
    @DisplayName("GET /api/v1/currency-conversion/USD/INR/100 should return 200 OK")
    void shouldReturn200ForValidConversion() throws Exception {
        CurrencyConversionResponseDto dto = CurrencyConversionResponseDto.builder()
                .orderId("SYNC-TEST-001")
                .from("USD")
                .to("INR")
                .quantity(new BigDecimal("100.00"))
                .conversionMultiple(new BigDecimal("84.5000"))
                .totalCalculatedAmount(new BigDecimal("8450.0000"))
                .status("COMPLETED")
                .environment("8100")
                .build();

        when(conversionService.calculateConversion(eq("USD"), eq("INR"), any(BigDecimal.class)))
                .thenReturn(dto);

        mockMvc.perform(get("/api/v1/currency-conversion/USD/INR/100.00")
                        .header("X-Correlation-Id", "test-corr-id")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.from").value("USD"))
                .andExpect(jsonPath("$.data.to").value("INR"))
                .andExpect(jsonPath("$.data.totalCalculatedAmount").value(8450.0000));
    }

    @Test
    @DisplayName("POST /api/v1/currency-conversion/orders should return 201 Created")
    void shouldReturn201ForOrderCreation() throws Exception {
        CurrencyConversionResponseDto dto = CurrencyConversionResponseDto.builder()
                .orderId("ORD-001")
                .from("USD")
                .to("INR")
                .quantity(new BigDecimal("100.00"))
                .conversionMultiple(new BigDecimal("84.5000"))
                .totalCalculatedAmount(new BigDecimal("8450.0000"))
                .status("COMPLETED")
                .environment("8100")
                .build();

        when(conversionService.createConversionOrder(any())).thenReturn(dto);

        String json = """
                {
                    "customerId": "CUST-1",
                    "from": "USD",
                    "to": "INR",
                    "quantity": 100.00
                }
                """;

        mockMvc.perform(post("/api/v1/currency-conversion/orders")
                        .header("X-Correlation-Id", "test-corr-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.orderId").value("ORD-001"));
    }
}
