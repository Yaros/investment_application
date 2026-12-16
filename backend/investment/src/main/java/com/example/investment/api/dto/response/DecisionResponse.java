package com.example.investment.api.dto.response;

import java.time.Instant;
import java.util.UUID;

public record DecisionResponse(
        UUID id,
        String decisionType,
        String comment,
        String approverName,
        Instant createdAt) {
}
