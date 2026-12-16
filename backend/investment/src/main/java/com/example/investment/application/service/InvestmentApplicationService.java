package com.example.investment.application.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.investment.api.dto.request.CreateApplicationRequest;
import com.example.investment.api.dto.response.ApplicationDetailsResponse;
import com.example.investment.api.dto.response.ApplicationResponse;
import com.example.investment.api.mapper.InvestmentApplicationMapper;
import com.example.investment.domain.enums.ApplicationStatus;
import com.example.investment.domain.model.InvestmentApplication;
import com.example.investment.infrastructure.persistence.repository.CostCenterRepository;
import com.example.investment.infrastructure.persistence.repository.InvestmentApplicationRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Validated
public class InvestmentApplicationService {

    private InvestmentApplicationRepository investmentApplicationRepository;
    private CostCenterRepository costCenterRepository;
    private InvestmentApplicationMapper investmentApplicationMapper;

    @Transactional
    public ApplicationResponse createApplication(CreateApplicationRequest request) {

        InvestmentApplication investmentApplication = investmentApplicationMapper.fromCreateRequest(request);
        investmentApplication.setCostCenter(costCenterRepository.getReferenceById(request.costCenterId()));

        String requesterId = SecurityContextHolder.getContext().getAuthentication().getName();
        investmentApplication.setRequesterId(requesterId);

        InvestmentApplication savedApplication = investmentApplicationRepository
                .save(investmentApplication);

        return investmentApplicationMapper.toResponse(savedApplication);
    }

    public Page<ApplicationResponse> getApplications(ApplicationStatus status, int page, int size) {
        return investmentApplicationRepository.findByStatusOrderByCreatedAtDesc(status, PageRequest.of(page, size))
                .map(investmentApplicationMapper::toResponse);
    }

    public ApplicationDetailsResponse getApplicationDetails(UUID id) {
        return investmentApplicationRepository.findById(id)
                .map(investmentApplicationMapper::toDetailsResponse)
                .orElseThrow(() -> new IllegalArgumentException("Application not found")); // TODO: Custom exception
    }

}
