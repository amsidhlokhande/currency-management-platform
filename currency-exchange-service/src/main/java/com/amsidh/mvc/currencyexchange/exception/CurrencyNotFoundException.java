package com.amsidh.mvc.currencyexchange.exception;

public class CurrencyNotFoundException extends BaseBusinessException {

    public CurrencyNotFoundException(String from, String to) {
        super("ERR_EXCHANGE_NOT_FOUND", from, to);
    }
}
