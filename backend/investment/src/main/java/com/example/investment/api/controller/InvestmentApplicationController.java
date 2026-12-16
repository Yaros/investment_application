package com.example.investment.api.controller;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.investment.api.dto.request.CreateApplicationRequest;
import com.example.investment.api.dto.response.ApplicationResponse;
import com.example.investment.api.dto.response.PageResponse;
import com.example.investment.domain.enums.ApplicationStatus;

import jakarta.validation.Valid;

import com.example.investment.application.service.InvestmentApplicationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class InvestmentApplicationController {

    private final InvestmentApplicationService applicationService;

    @PreAuthorize("hasRole('REQUESTER')")
    @PostMapping()
    public ApplicationResponse createApplication(@Valid @RequestBody CreateApplicationRequest request) {

        return applicationService.createApplication(request);
    }

    @PreAuthorize("hasAnyRole('REQUESTER', 'APPROVER')")
    @GetMapping
    public PageResponse<ApplicationResponse> getApplications(@RequestParam(defaultValue = "PENDING") ApplicationStatus status,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {

        Page<ApplicationResponse> pageData = applicationService.getApplications(status, page, size);

        return new PageResponse<>(
                pageData.getContent(),
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.isFirst(),
                pageData.isLast());
    }

}
