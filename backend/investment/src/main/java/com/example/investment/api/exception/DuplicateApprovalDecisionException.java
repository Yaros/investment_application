package com.example.investment.api.exception;

import java.util.UUID;

public class DuplicateApprovalDecisionException extends RuntimeException {

    public DuplicateApprovalDecisionException(UUID id, String approverId) {
        super("Investment application " + id + " already approved by " + approverId);
    }
}
