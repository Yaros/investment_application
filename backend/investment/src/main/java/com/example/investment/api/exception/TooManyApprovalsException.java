package com.example.investment.api.exception;

import java.util.UUID;

public class TooManyApprovalsException extends RuntimeException {

    public TooManyApprovalsException(UUID id) {
        super("Too many approvals for application: " + id);
    }
}
