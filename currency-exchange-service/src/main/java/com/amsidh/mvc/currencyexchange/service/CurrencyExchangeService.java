package com.amsidh.mvc.currencyexchange.service;

import com.amsidh.mvc.currencyexchange.dto.CreateRateRequestDto;
import com.amsidh.mvc.currencyexchange.dto.CurrencyExchangeResponseDto;

public interface CurrencyExchangeService {

    CurrencyExchangeResponseDto getExchangeRate(String from, String to);

    CurrencyExchangeResponseDto createOrUpdateExchangeRate(CreateRateRequestDto request);
}
