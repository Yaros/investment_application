package com.example.investment.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import com.example.investment.security.mock.JwtService;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {

        mockMvc.perform(get("/test/requester"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requesterCanAccessRequesterEndpoint() throws Exception {

        String token = jwtService.generateToken(
                "requester1",
                UserRole.REQUESTER);

        mockMvc.perform(get("/test/requester")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("requester"));
    }

    @Test
    void requesterCannotAccessApproverEndpoint() throws Exception {

        String token = jwtService.generateToken(
                "requester1",
                UserRole.REQUESTER);

        mockMvc.perform(get("/test/approver")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void approverCanAccessApproverEndpoint() throws Exception {

        String token = jwtService.generateToken(
                "approver1",
                UserRole.APPROVER);

        mockMvc.perform(get("/test/approver")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("approver"));
    }

    @Test
    void approverCannotAccessRequesterEndpoint() throws Exception {

        String token = jwtService.generateToken(
                "approver1",
                UserRole.APPROVER);

        mockMvc.perform(get("/test/requester")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldRejectMalformedToken() throws Exception {

        mockMvc.perform(get("/test/approver")
                .header(HttpHeaders.AUTHORIZATION, "Bearer malformed-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectEmptyToken() throws Exception {

        mockMvc.perform(get("/test/approver")
                .header(HttpHeaders.AUTHORIZATION, "Bearer "))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectMissingBearerPrefix() throws Exception {

        String token = jwtService.generateToken(
                "approver1",
                UserRole.APPROVER);

        mockMvc.perform(get("/test/approver")
                .header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isUnauthorized());
    }
}