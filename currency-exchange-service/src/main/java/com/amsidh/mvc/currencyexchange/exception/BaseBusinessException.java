package com.amsidh.mvc.currencyexchange.exception;

import lombok.Getter;

@Getter
public class BaseBusinessException extends RuntimeException {

    private final String errorCode;
    private final Object[] args;

    public BaseBusinessException(String errorCode, Object... args) {
        super(errorCode);
        this.errorCode = errorCode;
        this.args = args;
    }
}
