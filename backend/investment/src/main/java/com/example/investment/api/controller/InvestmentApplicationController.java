package com.example.investment.api.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.investment.api.dto.request.CreateApplicationRequest;
import com.example.investment.api.dto.response.ApplicationDetailsResponse;
import com.example.investment.api.dto.response.ApplicationResponse;
import com.example.investment.api.dto.response.PageResponse;
import com.example.investment.application.service.InvestmentApplicationService;
import com.example.investment.domain.enums.ApplicationStatus;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/applications")
@Validated
@RequiredArgsConstructor
public class InvestmentApplicationController {

    private final InvestmentApplicationService applicationService;

    @PreAuthorize("hasRole('REQUESTER')")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping()
    public ApplicationResponse createApplication(@Valid @RequestBody CreateApplicationRequest request) {

        return applicationService.createApplication(request);
    }

    @PreAuthorize("hasAnyRole('REQUESTER', 'APPROVER')")
    @GetMapping
    public PageResponse<ApplicationResponse> getApplications(
            @RequestParam(required = false) ApplicationStatus status,
            @Min(0) @RequestParam(name = "page", defaultValue = "0") int page,
            @Min(1) @Max(100) @RequestParam(name = "size", defaultValue = "20") int size) {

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

    @PreAuthorize("hasAnyRole('REQUESTER', 'APPROVER')")
    @GetMapping("/{id}")
    public ApplicationDetailsResponse getApplicationDetails(@PathVariable("id") UUID id) {

        return applicationService.getApplicationDetails(id);
    }

}
