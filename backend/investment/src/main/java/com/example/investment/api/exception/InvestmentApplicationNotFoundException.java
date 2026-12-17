package com.example.investment.api.exception;

import java.util.UUID;

public class InvestmentApplicationNotFoundException extends RuntimeException {

    public InvestmentApplicationNotFoundException(UUID id) {
        super("Investment application not found: " + id);
    }
}
