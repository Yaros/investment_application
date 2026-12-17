package com.example.investment.api.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.investment.api.dto.request.SubmitDecisionRequest;
import com.example.investment.api.dto.response.DecisionResponse;
import com.example.investment.application.service.ApprovalService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @PreAuthorize("hasRole('APPROVER')")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/{id}/decisions")
    public DecisionResponse submitDecision(@PathVariable("id") UUID id,
            @Valid @RequestBody SubmitDecisionRequest request) {

        return approvalService.submitDecision(id, request);
    }

}
