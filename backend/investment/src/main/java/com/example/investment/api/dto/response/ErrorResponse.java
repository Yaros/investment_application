package com.example.investment.api.dto.response;

public record ErrorResponse(
        String code,
        String message) {
}
