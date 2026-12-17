package com.example.investment.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.investment.api.dto.request.SubmitDecisionRequest;
import com.example.investment.api.dto.response.DecisionResponse;
import com.example.investment.api.exception.DuplicateApprovalDecisionException;
import com.example.investment.api.exception.InvestmentApplicationIsNotPendingException;
import com.example.investment.api.exception.InvestmentApplicationNotFoundException;
import com.example.investment.api.exception.TooManyApprovalsException;
import com.example.investment.api.mapper.DecisionMapper;
import com.example.investment.domain.enums.ApplicationStatus;
import com.example.investment.domain.enums.DecisionType;
import com.example.investment.domain.enums.EventType;
import com.example.investment.domain.model.ApprovalDecision;
import com.example.investment.domain.model.InvestmentApplication;
import com.example.investment.domain.model.Notification;
import com.example.investment.domain.model.OutboxEvent;
import com.example.investment.infrastructure.persistence.repository.ApprovalDecisionRepository;
import com.example.investment.infrastructure.persistence.repository.InvestmentApplicationRepository;
import com.example.investment.infrastructure.persistence.repository.OutboxEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApprovalService {

    private final ApprovalDecisionRepository approvalDecisionRepository;
    private final InvestmentApplicationRepository investmentApplicationRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final DecisionMapper decisionMapper;

    @Transactional
    public DecisionResponse submitDecision(UUID id, SubmitDecisionRequest request) {

        InvestmentApplication investmentApplication = investmentApplicationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new InvestmentApplicationNotFoundException(id));

        if (investmentApplication.getStatus() != ApplicationStatus.PENDING) {
            throw new InvestmentApplicationIsNotPendingException(id);
        }

        if (investmentApplication.getRequiredApprovals() <= investmentApplication.getApprovalDecisions().size()) {
            throw new TooManyApprovalsException(id);
        }

        ApprovalDecision approvalDecision = decisionMapper.toSubmitDecisionRequest(request);
        approvalDecision.setInvestmentApplication(investmentApplication);
        approvalDecision.setCreatedAt(Instant.now());

        String approverId = SecurityContextHolder.getContext().getAuthentication().getName();

        if (approvalDecisionRepository.existsByInvestmentApplicationIdAndApproverId(id, approverId)) {

            throw new DuplicateApprovalDecisionException(id, approverId);
        }

        approvalDecision.setApproverId(approverId);

        ApprovalDecision savedDecision = approvalDecisionRepository.save(approvalDecision);

        log.info("Submitted approval decision for investment application {} by approver {}", id, approverId);

        if (approvalDecision.getDecisionType() == DecisionType.REJECT) {
            investmentApplication.setStatus(ApplicationStatus.REJECTED);
        } else if (investmentApplication.getRequiredApprovals()
                - investmentApplication.getApprovalDecisions().size() == 1) {
            investmentApplication.setStatus(ApplicationStatus.APPROVED);
        }

        if (investmentApplication.getStatus() != ApplicationStatus.PENDING) {
            investmentApplication.setUpdatedAt(Instant.now());
            InvestmentApplication savedApplication = investmentApplicationRepository.save(investmentApplication);
            log.info("Investment application {} has been {}", savedApplication.getId(), savedApplication.getStatus());

            // Create an outbox event for the notification
            Notification payload = new Notification(
                    savedApplication.getId(),
                    savedApplication.getRequesterId(),
                    savedApplication.getStatus(),
                    savedApplication.getAmount(),
                    savedApplication.getCurrency().getCurrencyCode(),
                    savedApplication.getAmountEur());

            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .applicationId(savedApplication.getId())
                    .eventType(savedApplication.getStatus() == ApplicationStatus.APPROVED
                            ? EventType.INVESTMENT_APPLICATION_APPROVED
                            : EventType.INVESTMENT_APPLICATION_REJECTED)
                    .payload(payload)
                    .createdAt(Instant.now())
                    .build();

            outboxEventRepository.save(outboxEvent);
        }

        return decisionMapper.toResponse(savedDecision);
    }

}
