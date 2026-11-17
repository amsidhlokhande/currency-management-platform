package com.amsidh.mvc.currencyexchange.service.impl;

import com.amsidh.mvc.currencyexchange.entity.ErrorMessageCatalog;
import com.amsidh.mvc.currencyexchange.repository.ErrorMessageCatalogRepository;
import com.amsidh.mvc.currencyexchange.service.ErrorCatalogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class ErrorCatalogServiceImpl implements ErrorCatalogService {

    private final ErrorMessageCatalogRepository repository;

    @Value("${spring.application.name:currency-exchange-service}")
    private String serviceName;

    // Fast in-memory cache to prevent repeated database queries for exception flows
    private final Map<String, ErrorMessageCatalog> cache = new ConcurrentHashMap<>();

    @Override
    public String resolveMessage(String errorCode, Locale locale, Object... args) {
        String lang = (locale != null && locale.getLanguage() != null && !locale.getLanguage().isBlank())
                ? locale.getLanguage().toLowerCase()
                : "en";

        ErrorMessageCatalog catalogEntry = findCatalogEntry(errorCode, lang);

        if (catalogEntry == null && !lang.equals("en")) {
            // Fallback to English
            catalogEntry = findCatalogEntry(errorCode, "en");
        }

        if (catalogEntry != null) {
            try {
                if (args != null && args.length > 0) {
                    return MessageFormat.format(catalogEntry.getErrorMessage(), args);
                }
                return catalogEntry.getErrorMessage();
            } catch (Exception ex) {
                log.warn("Failed formatting error message: {}", ex.getMessage());
                return catalogEntry.getErrorMessage();
            }
        }

        return "Error occurred: " + errorCode;
    }

    @Override
    public int resolveHttpStatus(String errorCode) {
        ErrorMessageCatalog catalogEntry = findCatalogEntry(errorCode, "en");
        if (catalogEntry != null && catalogEntry.getHttpStatusCode() != null) {
            return catalogEntry.getHttpStatusCode();
        }
        return 500;
    }

    private ErrorMessageCatalog findCatalogEntry(String errorCode, String lang) {
        String cacheKey = serviceName + ":" + errorCode + ":" + lang;
        return cache.computeIfAbsent(cacheKey, key -> {
            Optional<ErrorMessageCatalog> opt = repository.findByIdServiceNameAndIdErrorCodeAndIdLanguageCode(
                    serviceName, errorCode, lang);
            return opt.orElse(null);
        });
    }
}
