package com.example.investment.api.exception;

import java.util.UUID;

public class InvestmentApplicationIsNotPendingException extends RuntimeException {

    public InvestmentApplicationIsNotPendingException(UUID id) {
        super("Investment application is not pending: " + id);
    }
}
