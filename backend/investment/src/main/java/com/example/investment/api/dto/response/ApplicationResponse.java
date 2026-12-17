package com.example.investment.api.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        String title,
        String description,
        BigDecimal amount,
        String currency,
        BigDecimal amountEur,
        String status,
        int requiredApprovals,
        String requesterId,
        String costCenter,
        String category,
        Instant createdAt,
        Instant updatedAt) {
}