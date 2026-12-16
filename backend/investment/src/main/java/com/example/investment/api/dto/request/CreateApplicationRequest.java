package com.example.investment.api.dto.request;

import java.util.UUID;

public record CreateApplicationRequest(
        String title,
        String description,
        String currency,
        Double amount,
        UUID costCenterId
) {
}