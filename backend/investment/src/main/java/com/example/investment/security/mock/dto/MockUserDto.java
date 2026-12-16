package com.example.investment.security.mock.dto;

import com.example.investment.security.UserRole;

public record MockUserDto(
        String username,
        UserRole role) {
}
