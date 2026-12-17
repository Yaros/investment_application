package com.example.investment.api.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateApplicationRequest(
        @NotBlank @Size(max = 255) String title,
        @NotBlank @Size(max = 1024) String description,
        @NotBlank @Size(max = 3) String currency,
        @NotNull @Positive BigDecimal amount,
        @NotNull UUID costCenterId
) {
}