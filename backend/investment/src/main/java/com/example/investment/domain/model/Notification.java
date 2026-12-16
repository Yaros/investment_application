package com.example.investment.domain.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.UUID;

import com.example.investment.domain.enums.ApplicationStatus;

public record Notification(UUID applicationId, String requesterId, ApplicationStatus status, BigDecimal amount,
        String currency, BigDecimal amountEur) implements Serializable {
}
