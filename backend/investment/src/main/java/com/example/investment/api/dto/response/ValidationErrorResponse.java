package com.example.investment.api.dto.response;

import java.util.List;

public record ValidationErrorResponse(
        List<String> errors) {
}
