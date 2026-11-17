package com.amsidh.mvc.currencyexchange.controller;

import com.amsidh.mvc.currencyexchange.dto.CurrencyExchangeResponseDto;
import com.amsidh.mvc.currencyexchange.exception.CurrencyNotFoundException;
import com.amsidh.mvc.currencyexchange.exception.GlobalExceptionHandler;
import com.amsidh.mvc.currencyexchange.filter.LocaleContextFilter;
import com.amsidh.mvc.currencyexchange.service.CurrencyExchangeService;
import com.amsidh.mvc.currencyexchange.service.ErrorCatalogService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CurrencyExchangeController.class)
@Import({GlobalExceptionHandler.class, LocaleContextFilter.class})
class CurrencyExchangeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CurrencyExchangeService currencyExchangeService;

    @MockBean
    private ErrorCatalogService errorCatalogService;

    @Test
    @DisplayName("GET /api/v1/currency-exchange/USD/INR should return 200 OK")
    void shouldReturn200ForValidPair() throws Exception {
        CurrencyExchangeResponseDto dto = CurrencyExchangeResponseDto.builder()
                .id(10001L)
                .from("USD")
                .to("INR")
                .conversionMultiple(new BigDecimal("84.5000"))
                .environment("8000")
                .build();

        when(currencyExchangeService.getExchangeRate("USD", "INR")).thenReturn(dto);

        mockMvc.perform(get("/api/v1/currency-exchange/USD/INR")
                        .header("X-Correlation-Id", "test-corr-id")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data.from").value("USD"))
                .andExpect(jsonPath("$.data.to").value("INR"))
                .andExpect(jsonPath("$.data.conversionMultiple").value(84.5000));
    }

    @Test
    @DisplayName("GET /api/v1/currency-exchange/USD/XYZ with Accept-Language: mr should return localized Marathi error")
    void shouldReturnLocalizedMarathiErrorWhenNotFound() throws Exception {
        when(currencyExchangeService.getExchangeRate("USD", "XYZ"))
                .thenThrow(new CurrencyNotFoundException("USD", "XYZ"));
        when(errorCatalogService.resolveMessage(eq("ERR_EXCHANGE_NOT_FOUND"), any(), any(Object[].class)))
                .thenReturn("दिलेल्या चलन जोडीसाठी विनिमय दर सापडला नाही: USD ते XYZ");
        when(errorCatalogService.resolveHttpStatus("ERR_EXCHANGE_NOT_FOUND")).thenReturn(404);

        mockMvc.perform(get("/api/v1/currency-exchange/USD/XYZ")
                        .header("Accept-Language", "mr")
                        .header("X-Correlation-Id", "test-corr-id")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.errorCode").value("ERR_EXCHANGE_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("दिलेल्या चलन जोडीसाठी विनिमय दर सापडला नाही: USD ते XYZ"));
    }
}
