package com.example.investment.api.exception;

public class AmountNotValidException extends RuntimeException {

    public AmountNotValidException(String message) {
        super(message);
    }
}
