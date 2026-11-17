package com.amsidh.mvc.currencyconversion.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class RateCacheService {

    // Fast in-memory CQRS cache (eliminates blocking HTTP calls)
    private final Map<String, BigDecimal> localRateCache = new ConcurrentHashMap<>();

    public RateCacheService() {
        // Seed default rates
        localRateCache.put("USD:INR", new BigDecimal("84.5000"));
        localRateCache.put("EUR:INR", new BigDecimal("91.2000"));
        localRateCache.put("GBP:INR", new BigDecimal("107.8000"));
        localRateCache.put("EUR:USD", new BigDecimal("1.0800"));
        localRateCache.put("USD:JPY", new BigDecimal("152.3000"));
    }

    public BigDecimal getExchangeRate(String from, String to) {
        String key = from.toUpperCase() + ":" + to.toUpperCase();
        BigDecimal rate = localRateCache.get(key);
        if (rate == null) {
            log.warn("Rate not in local cache for [{}], using baseline 84.50", key);
            return new BigDecimal("84.5000");
        }
        return rate;
    }

    public void updateRate(String from, String to, BigDecimal rate) {
        String key = from.toUpperCase() + ":" + to.toUpperCase();
        localRateCache.put(key, rate);
        log.info("CQRS local rate cache updated: [{} = {}]", key, rate);
    }
}
