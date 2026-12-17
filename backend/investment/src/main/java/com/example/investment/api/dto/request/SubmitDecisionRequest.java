package com.example.investment.api.dto.request;

import com.example.investment.domain.enums.DecisionType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitDecisionRequest(
        @NotNull DecisionType decisionType,
        @Size(max = 1024) String comment) {
}
