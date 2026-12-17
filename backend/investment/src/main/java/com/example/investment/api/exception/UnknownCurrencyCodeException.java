package com.example.investment.api.exception;

public class UnknownCurrencyCodeException extends RuntimeException {

    public UnknownCurrencyCodeException(String message) {
        super(message);
    }
}
