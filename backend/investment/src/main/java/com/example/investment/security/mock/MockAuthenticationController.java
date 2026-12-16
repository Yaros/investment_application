package com.example.investment.security.mock;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.investment.security.UserRole;
import com.example.investment.security.mock.dto.LoginRequest;
import com.example.investment.security.mock.dto.LoginResponse;
import com.example.investment.security.mock.dto.MockUserDto;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class MockAuthenticationController {

    private final JwtService jwtService;
    private final MockUserRepository mockUserRepository;

    @GetMapping("/users")
    public List<MockUserDto> users() {
        return mockUserRepository.findAll();
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {

        UserRole role = mockUserRepository.findRole(request.username())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(
                request.username(),
                role);

        return new LoginResponse(token);
    }

}
