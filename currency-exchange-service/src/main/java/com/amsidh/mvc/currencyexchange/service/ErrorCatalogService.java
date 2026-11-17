package com.amsidh.mvc.currencyexchange.service;

import java.util.Locale;

public interface ErrorCatalogService {

    String resolveMessage(String errorCode, Locale locale, Object... args);

    int resolveHttpStatus(String errorCode);
}
