package com.example.investment.api.dto.response;

import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name) {
}
