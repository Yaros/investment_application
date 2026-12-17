package com.example.investment.security.mock;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.example.investment.security.UserRole;
import com.example.investment.security.mock.dto.MockUserDto;

@Component
public class MockUserRepository {
    private final Map<String, UserRole> users = Map.of(
            "requester1", UserRole.REQUESTER,
            "requester2", UserRole.REQUESTER,
            "approver1", UserRole.APPROVER,
            "approver2", UserRole.APPROVER,
            "approver3", UserRole.APPROVER,
            "approver4", UserRole.APPROVER);

    public Optional<UserRole> findRole(String username) {
        return Optional.ofNullable(users.get(username));
    }

    public List<MockUserDto> findAll() {
        return users.entrySet().stream()
                .map(entry -> new MockUserDto(entry.getKey(), entry.getValue()))
                .toList();
    }
}
