package com.example.investment.application.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.investment.api.dto.request.CreateApplicationRequest;
import com.example.investment.api.dto.response.ApplicationDetailsResponse;
import com.example.investment.api.dto.response.ApplicationResponse;
import com.example.investment.api.exception.AmountNotValidException;
import com.example.investment.api.exception.ConversionRateNotFoundException;
import com.example.investment.api.exception.InvestmentApplicationNotFoundException;
import com.example.investment.api.exception.UnknownCurrencyCodeException;
import com.example.investment.api.mapper.InvestmentApplicationMapper;
import com.example.investment.application.port.CurrencyExchangeService;
import com.example.investment.domain.enums.ApplicationStatus;
import com.example.investment.domain.model.InvestmentApplication;
import com.example.investment.domain.policy.ApprovalPolicy;
import com.example.investment.infrastructure.persistence.repository.CostCenterRepository;
import com.example.investment.infrastructure.persistence.repository.InvestmentApplicationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvestmentApplicationService {

    private static final Currency EUR_CURRENCY = Currency.getInstance("EUR");

    private final InvestmentApplicationRepository investmentApplicationRepository;
    private final CostCenterRepository costCenterRepository;
    private final InvestmentApplicationMapper investmentApplicationMapper;
    private final CurrencyExchangeService currencyExchangeService;
    private final ApprovalPolicy approvalPolicy;

    @Transactional
    public ApplicationResponse createApplication(CreateApplicationRequest request) {

        Currency currency = null;
        try {
            currency = Currency.getInstance(request.currency());
        } catch (IllegalArgumentException IAEx) {
            throw new UnknownCurrencyCodeException("Unknown currency code " + request.currency());
        }

        validateAmount(request.amount(), currency);

        BigDecimal amountEur = request.amount();

        if (!EUR_CURRENCY.getCurrencyCode().equals(currency.getCurrencyCode())) {
            amountEur = currencyExchangeService.convert(
                    request.amount(),
                    currency,
                    EUR_CURRENCY);

            if (amountEur == null) {
                throw new ConversionRateNotFoundException(
                        "Conversion rate not found for currencies " + request.currency()
                                + " and " + EUR_CURRENCY.getCurrencyCode());
            }
        }

        int requiredApprovers = approvalPolicy.calculateRequiredApprovers(amountEur);

        InvestmentApplication investmentApplication = investmentApplicationMapper.fromCreateRequest(request);
        investmentApplication.setCostCenter(costCenterRepository.getReferenceById(request.costCenterId()));
        investmentApplication.setAmountEur(amountEur);
        investmentApplication.setRequiredApprovals(requiredApprovers);
        if (requiredApprovers == 0) {
            investmentApplication.setStatus(ApplicationStatus.APPROVED);
        } else {
            investmentApplication.setStatus(ApplicationStatus.PENDING);
        }

        String requesterId = SecurityContextHolder.getContext().getAuthentication().getName();
        investmentApplication.setRequesterId(requesterId);

        Instant now = Instant.now();
        investmentApplication.setCreatedAt(now);
        investmentApplication.setUpdatedAt(now);

        InvestmentApplication savedApplication = investmentApplicationRepository
                .save(investmentApplication);

        log.info("Created investment application with ID: {} by requester {}", savedApplication.getId(), requesterId);

        return investmentApplicationMapper.toResponse(savedApplication);
    }

    public Page<ApplicationResponse> getApplications(ApplicationStatus status, int page, int size) {
        if (status == null) {
            return investmentApplicationRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size))
                    .map(investmentApplicationMapper::toResponse);

        }
        return investmentApplicationRepository.findByStatusOrderByCreatedAtDesc(status, PageRequest.of(page, size))
                .map(investmentApplicationMapper::toResponse);
    }

    public ApplicationDetailsResponse getApplicationDetails(UUID id) {
        return investmentApplicationRepository.findById(id)
                .map(investmentApplicationMapper::toDetailsResponse)
                .orElseThrow(() -> new InvestmentApplicationNotFoundException(id));
    }

    private void validateAmount(BigDecimal amount, Currency currency) {

        int scale = currency.getDefaultFractionDigits();

        if (amount.scale() > scale) {
            throw new AmountNotValidException("Too many fractional digits for currency " + currency.getCurrencyCode()
                    + ". Expected scale: " + scale + ", but got: " + amount.scale());
        }
    }
}
