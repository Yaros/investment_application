package com.example.investment.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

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
import com.example.investment.domain.model.OutboxEvent;
import com.example.investment.infrastructure.persistence.repository.ApprovalDecisionRepository;
import com.example.investment.infrastructure.persistence.repository.InvestmentApplicationRepository;
import com.example.investment.infrastructure.persistence.repository.OutboxEventRepository;

@ExtendWith(MockitoExtension.class)
class ApprovalServiceTest {

    @Mock
    private ApprovalDecisionRepository approvalDecisionRepository;

    @Mock
    private InvestmentApplicationRepository investmentApplicationRepository;

    @Mock
    private OutboxEventRepository outboxEventRepository;

    @Mock
    private DecisionMapper decisionMapper;

    @InjectMocks
    private ApprovalService approvalService;

    private UUID applicationId;
    private InvestmentApplication application;
    private ApprovalDecision decision;
    private DecisionResponse decisionResponse;
    private AtomicReference<ApplicationStatus> status;

    @BeforeEach
    void setUp() {

        applicationId = UUID.randomUUID();

        application = mock(InvestmentApplication.class);
        decision = mock(ApprovalDecision.class);
        decisionResponse = mock(DecisionResponse.class);

        status = new AtomicReference<>(ApplicationStatus.PENDING);

        lenient().when(application.getStatus()).thenAnswer(invocation -> status.get());

        lenient().doAnswer(invocation -> {
            status.set(invocation.getArgument(0));
            return null;
        }).when(application).setStatus(any(ApplicationStatus.class));

        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "approver1",
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_APPROVER"))));

        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldThrowWhenApplicationNotFound() {

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);

        when(investmentApplicationRepository.findByIdForUpdate(applicationId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> approvalService.submitDecision(applicationId, request))
                .isInstanceOf(InvestmentApplicationNotFoundException.class);

        verifyNoInteractions(
                approvalDecisionRepository,
                outboxEventRepository,
                decisionMapper);
    }

    @Test
    void shouldRejectDecisionWhenApplicationAlreadyApproved() {

        status.set(ApplicationStatus.APPROVED);

        when(investmentApplicationRepository.findByIdForUpdate(applicationId)).thenReturn(Optional.of(application));

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);

        assertThatThrownBy(() -> approvalService.submitDecision(applicationId, request))
                .isInstanceOf(InvestmentApplicationIsNotPendingException.class);

        verifyNoInteractions(
                approvalDecisionRepository,
                outboxEventRepository);
    }

    @Test
    void shouldRejectDecisionWhenApplicationAlreadyRejected() {

        status.set(ApplicationStatus.REJECTED);

        when(investmentApplicationRepository.findByIdForUpdate(applicationId)).thenReturn(Optional.of(application));

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);

        assertThatThrownBy(() -> approvalService.submitDecision(applicationId, request))
                .isInstanceOf(InvestmentApplicationIsNotPendingException.class);

        verifyNoInteractions(
                approvalDecisionRepository,
                outboxEventRepository);
    }

    @Test
    void shouldThrowWhenRequiredApprovalsAlreadyReached() {

        mockApplication(2, 2);

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);

        assertThatThrownBy(() -> approvalService.submitDecision(applicationId, request))
                .isInstanceOf(TooManyApprovalsException.class);

        verify(approvalDecisionRepository, never()).save(any());

        verifyNoInteractions(outboxEventRepository);
    }

    @Test
    void shouldRemainPendingWhenMoreApprovalsAreRequired() {

        mockApplication(3, 0);
        mockDecision(DecisionType.APPROVE);

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);

        DecisionResponse result = approvalService.submitDecision(applicationId, request);

        assertThat(result).isSameAs(decisionResponse);
        assertThat(status.get()).isEqualTo(ApplicationStatus.PENDING);

        verify(decision).setInvestmentApplication(application);
        verify(decision).setApproverId("approver1");
        verify(decision).setCreatedAt(any(Instant.class));
        verify(approvalDecisionRepository).save(decision);
        verify(investmentApplicationRepository, never()).save(any());

        verifyNoInteractions(outboxEventRepository);
    }

    private void mockApplicationForNotification() {
        when(application.getId()).thenReturn(applicationId);
        when(application.getRequesterId()).thenReturn("requester1");
        when(application.getAmount()).thenReturn(new BigDecimal("2000.00"));
        when(application.getAmountEur()).thenReturn(new BigDecimal("2000.00"));
        when(application.getCurrency()).thenReturn(Currency.getInstance("EUR"));
        when(investmentApplicationRepository.save(application)).thenReturn(application);
    }

    @Test
    void shouldApproveApplicationWhenRequiredApprovalsReached() {

        mockApplication(2, 1);
        mockDecision(DecisionType.APPROVE);
        mockApplicationForNotification();

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);
        DecisionResponse result = approvalService.submitDecision(applicationId, request);

        assertThat(result).isSameAs(decisionResponse);
        assertThat(status.get()).isEqualTo(ApplicationStatus.APPROVED);

        verify(investmentApplicationRepository).save(application);
        verify(application).setUpdatedAt(any(Instant.class));

        ArgumentCaptor<OutboxEvent> eventCaptor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxEventRepository).save(eventCaptor.capture());

        OutboxEvent event = eventCaptor.getValue();
        assertThat(event.getEventType()).isEqualTo(EventType.INVESTMENT_APPLICATION_APPROVED);
    }

    @Test
    void shouldRejectApplicationImmediately() {

        mockApplication(3, 0);
        mockDecision(DecisionType.REJECT);
        mockApplicationForNotification();

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);

        approvalService.submitDecision(applicationId, request);

        assertThat(status.get()).isEqualTo(ApplicationStatus.REJECTED);

        verify(investmentApplicationRepository).save(application);

        ArgumentCaptor<OutboxEvent> eventCaptor = ArgumentCaptor.forClass(OutboxEvent.class);
        verify(outboxEventRepository).save(eventCaptor.capture());

        assertThat(eventCaptor.getValue().getEventType()).isEqualTo(EventType.INVESTMENT_APPLICATION_REJECTED);
    }

    @Test
    void shouldRejectEvenWhenOneApprovalRemaining() {

        mockApplication(2, 1);
        mockDecision(DecisionType.REJECT);
        mockApplicationForNotification();

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);

        approvalService.submitDecision(applicationId, request);

        assertThat(status.get()).isEqualTo(ApplicationStatus.REJECTED);

        ArgumentCaptor<OutboxEvent> eventCaptor = ArgumentCaptor.forClass(OutboxEvent.class);

        verify(outboxEventRepository).save(eventCaptor.capture());

        assertThat(eventCaptor.getValue().getEventType()).isEqualTo(EventType.INVESTMENT_APPLICATION_REJECTED);
    }

    @Test
    void shouldUseAuthenticatedUserAsApprover() {

        mockApplication(3, 0);
        mockDecision(DecisionType.APPROVE);

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);

        approvalService.submitDecision(applicationId, request);

        verify(decision).setApproverId("approver1");
    }

    @Test
    void shouldRejectDuplicateDecision() {

        mockApplication(3, 1);
        mockDecision(DecisionType.APPROVE);

        when(approvalDecisionRepository.existsByInvestmentApplicationIdAndApproverId(applicationId, "approver1"))
                .thenReturn(true);

        SubmitDecisionRequest request = mock(SubmitDecisionRequest.class);

        assertThatThrownBy(() -> approvalService.submitDecision(applicationId, request))
                .isInstanceOf(DuplicateApprovalDecisionException.class);

        verify(approvalDecisionRepository, never()).save(any());

        verifyNoInteractions(outboxEventRepository);
    }

    private void mockApplication(int requiredApprovals, int existingDecisions) {

        when(investmentApplicationRepository.findByIdForUpdate(applicationId)).thenReturn(Optional.of(application));
        when(application.getRequiredApprovals()).thenReturn(requiredApprovals);

        List<ApprovalDecision> decisions = IntStream.range(0, existingDecisions)
                .mapToObj(i -> mock(ApprovalDecision.class))
                .toList();
        when(application.getApprovalDecisions()).thenReturn(decisions);
    }

    private void mockDecision(DecisionType type) {

        when(decisionMapper.toSubmitDecisionRequest(any())).thenReturn(decision);
        lenient().when(decision.getDecisionType()).thenReturn(type);
        lenient().when(approvalDecisionRepository.save(decision)).thenReturn(decision);
        lenient().when(decisionMapper.toResponse(decision)).thenReturn(decisionResponse);
    }
}
