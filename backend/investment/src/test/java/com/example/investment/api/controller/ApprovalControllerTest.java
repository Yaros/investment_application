package com.example.investment.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.investment.api.dto.request.SubmitDecisionRequest;
import com.example.investment.api.dto.response.DecisionResponse;
import com.example.investment.application.service.ApprovalService;
import com.example.investment.domain.enums.DecisionType;
import com.example.investment.security.mock.JwtService;

@WebMvcTest(ApprovalController.class)
@AutoConfigureMockMvc(addFilters = false)
class ApprovalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApprovalService approvalService;

    @MockitoBean
    private JwtService jwtService;

    private static final UUID APPLICATION_ID = UUID.fromString("01912345-6789-7000-8000-123456789abc");

    private static final UUID DECISION_ID = UUID.fromString("01912345-6789-7000-8000-987654321abc");

    private static final String ENDPOINT = "/api/applications/{id}/decisions";

    @Test
    void shouldSubmitApprovalDecision() throws Exception {

        DecisionResponse response = new DecisionResponse(
                DECISION_ID,
                "APPROVE",
                "Looks good",
                "approver1",
                Instant.parse("2026-01-01T12:00:00Z"));

        when(approvalService.submitDecision(
                eq(APPLICATION_ID),
                any(SubmitDecisionRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post(ENDPOINT, APPLICATION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "decisionType": "APPROVE",
                          "comment": "Looks good"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id")
                        .value(DECISION_ID.toString()))
                .andExpect(jsonPath("$.decisionType")
                        .value("APPROVE"))
                .andExpect(jsonPath("$.comment")
                        .value("Looks good"))
                .andExpect(jsonPath("$.approverId")
                        .value("approver1"))
                .andExpect(jsonPath("$.createdAt")
                        .value("2026-01-01T12:00:00Z"));

        verify(approvalService).submitDecision(
                eq(APPLICATION_ID),
                eq(new SubmitDecisionRequest(
                        DecisionType.APPROVE,
                        "Looks good")));
    }

    @Test
    void shouldSubmitRejectionDecision() throws Exception {

        DecisionResponse response = new DecisionResponse(
                DECISION_ID,
                "REJECT",
                "Budget exceeded",
                "approver2",
                Instant.parse("2026-01-01T12:00:00Z"));

        when(approvalService.submitDecision(
                eq(APPLICATION_ID),
                any(SubmitDecisionRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post(ENDPOINT, APPLICATION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "decisionType": "REJECT",
                          "comment": "Budget exceeded"
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.decisionType")
                        .value("REJECT"))
                .andExpect(jsonPath("$.comment")
                        .value("Budget exceeded"));

        verify(approvalService).submitDecision(
                eq(APPLICATION_ID),
                eq(new SubmitDecisionRequest(
                        DecisionType.REJECT,
                        "Budget exceeded")));
    }

    @Test
    void shouldReturn400WhenDecisionTypeIsMissing() throws Exception {

        mockMvc.perform(post(ENDPOINT, APPLICATION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "comment": "Looks good"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(approvalService);
    }

    @Test
    void shouldReturn400WhenDecisionTypeIsNull() throws Exception {

        mockMvc.perform(post(ENDPOINT, APPLICATION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "decisionType": null,
                          "comment": "Looks good"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(approvalService);
    }

    @Test
    void shouldReturn400WhenDecisionTypeExceedsMaxLength()
            throws Exception {

        String longDecisionType = "A".repeat(51);

        mockMvc.perform(post(ENDPOINT, APPLICATION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "decisionType": "%s"
                        }
                        """.formatted(longDecisionType)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(approvalService);
    }

    @Test
    void shouldReturn400WhenCommentExceedsMaxLength()
            throws Exception {

        String longComment = "A".repeat(1025);

        mockMvc.perform(post(ENDPOINT, APPLICATION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "decisionType": "APPROVE",
                          "comment": "%s"
                        }
                        """.formatted(longComment)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(approvalService);
    }

    @Test
    void shouldReturn400ForInvalidApplicationId() throws Exception {

        mockMvc.perform(post(ENDPOINT, "invalid-uuid")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "decisionType": "APPROVE"
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(approvalService);
    }

    @Test
    void shouldReturn400ForMissingRequestBody() throws Exception {

        mockMvc.perform(post(ENDPOINT, APPLICATION_ID)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(approvalService);
    }

    @Test
    void shouldReturn400ForMalformedJson() throws Exception {

        mockMvc.perform(post(ENDPOINT, APPLICATION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "decisionType": "APPROVE",
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(approvalService);
    }

    @Test
    void shouldReturn400ForBlankDecisionType() throws Exception {

        mockMvc.perform(post(ENDPOINT, APPLICATION_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "decisionType": " "
                        }
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(approvalService);
    }
}