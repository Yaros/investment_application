package com.example.investment.api.dto.response;

import java.util.UUID;

public record CostCenterResponse(
        UUID id,
        String name) {
}
