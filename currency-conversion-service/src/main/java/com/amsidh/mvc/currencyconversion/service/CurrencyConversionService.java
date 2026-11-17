package com.amsidh.mvc.currencyconversion.service;

import com.amsidh.mvc.currencyconversion.dto.ConversionOrderRequestDto;
import com.amsidh.mvc.currencyconversion.dto.CurrencyConversionResponseDto;

import java.math.BigDecimal;

public interface CurrencyConversionService {

    CurrencyConversionResponseDto calculateConversion(String from, String to, BigDecimal quantity);

    CurrencyConversionResponseDto createConversionOrder(ConversionOrderRequestDto request);

    CurrencyConversionResponseDto getOrderStatus(String orderId);
}
