package com.example.investment.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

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

@ExtendWith(MockitoExtension.class)
class InvestmentApplicationServiceTest {

    @Mock
    private InvestmentApplicationRepository investmentApplicationRepository;

    @Mock
    private CostCenterRepository costCenterRepository;

    @Mock
    private InvestmentApplicationMapper investmentApplicationMapper;

    @Mock
    private CurrencyExchangeService currencyExchangeService;

    @Mock
    private ApprovalPolicy approvalPolicy;

    @InjectMocks
    private InvestmentApplicationService service;

    private UUID applicationId;
    private UUID costCenterId;

    private InvestmentApplication application;
    private ApplicationResponse applicationResponse;

    @BeforeEach
    void setUp() {

        applicationId = UUID.randomUUID();
        costCenterId = UUID.randomUUID();

        application = mock(InvestmentApplication.class);
        applicationResponse = mock(ApplicationResponse.class);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "requester1",
                        null,
                        List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldCreateApplicationInEur() {

        BigDecimal amount = new BigDecimal("2500.00");

        CreateApplicationRequest request = mockRequest("EUR", amount);

        when(request.costCenterId()).thenReturn(costCenterId);
        when(approvalPolicy.calculateRequiredApprovers(amount)).thenReturn(3);

        mockSave(request);

        ApplicationResponse result = service.createApplication(request);

        assertThat(result).isSameAs(applicationResponse);

        verify(application).setAmountEur(amount);
        verify(application).setRequiredApprovals(3);
        verify(application).setStatus(ApplicationStatus.PENDING);
        verify(application).setRequesterId("requester1");
        verify(application).setCreatedAt(any());
        verify(investmentApplicationRepository).save(application);

        verifyNoInteractions(currencyExchangeService);
    }

    @Test
    void shouldConvertCurrencyBeforeCalculatingApprovals() {

        BigDecimal amountUsd = new BigDecimal("3000.00");
        BigDecimal amountEur = new BigDecimal("2700.00");

        Currency usd = Currency.getInstance("USD");
        Currency eur = Currency.getInstance("EUR");

        CreateApplicationRequest request = mockRequest("USD", amountUsd);

        when(request.costCenterId()).thenReturn(costCenterId);
        when(currencyExchangeService.convert(amountUsd, usd, eur)).thenReturn(amountEur);
        when(approvalPolicy.calculateRequiredApprovers(amountEur)).thenReturn(3);

        mockSave(request);

        service.createApplication(request);

        verify(currencyExchangeService).convert(amountUsd, usd, eur);
        verify(approvalPolicy).calculateRequiredApprovers(amountEur);
        verify(application).setAmountEur(amountEur);
        verify(application).setRequiredApprovals(3);
    }

    @Test
    void shouldThrowWhenConversionRateNotFound() {

        BigDecimal amount = new BigDecimal("1000.00");
        CreateApplicationRequest request = mockRequest("USD", amount);

        when(currencyExchangeService.convert(
                amount,
                Currency.getInstance("USD"),
                Currency.getInstance("EUR")))
                .thenReturn(null);

        assertThatThrownBy(() -> service.createApplication(request))
                .isInstanceOf(ConversionRateNotFoundException.class);

        verifyNoInteractions(
                investmentApplicationRepository,
                costCenterRepository,
                investmentApplicationMapper,
                approvalPolicy);
    }

    @Test
    void shouldThrowWhenUnknownCurrencyCode() {

        BigDecimal amount = new BigDecimal("1000.00");
        CreateApplicationRequest request = mockRequest("AAA", amount);

        assertThatThrownBy(() -> service.createApplication(request))
                .isInstanceOf(UnknownCurrencyCodeException.class);

        verifyNoInteractions(
                investmentApplicationRepository,
                costCenterRepository,
                investmentApplicationMapper,
                approvalPolicy);
    }

    @Test
    void shouldRejectAmountWithTooManyFractionalDigits() {

        CreateApplicationRequest request = mockRequest(
                "EUR",
                new BigDecimal("100.123"));

        assertThatThrownBy(() -> service.createApplication(request))
                .isInstanceOf(AmountNotValidException.class)
                .hasMessageContaining("Too many fractional digits");

        verifyNoInteractions(
                investmentApplicationRepository,
                costCenterRepository,
                investmentApplicationMapper,
                currencyExchangeService,
                approvalPolicy);
    }

    @Test
    void shouldAcceptAmountWithCorrectFractionalDigits() {

        BigDecimal amount = new BigDecimal("100.12");
        CreateApplicationRequest request = mockRequest("EUR", amount);

        when(request.costCenterId()).thenReturn(costCenterId);
        when(approvalPolicy.calculateRequiredApprovers(amount)).thenReturn(1);

        mockSave(request);

        assertThatCode(() -> service.createApplication(request))
                .doesNotThrowAnyException();

        verify(investmentApplicationRepository).save(application);
    }

    @Test
    void shouldApproveApplicationWhenNoApprovalsRequired() {

        BigDecimal amount = new BigDecimal("0.00");
        CreateApplicationRequest request = mockRequest("EUR", amount);

        when(request.costCenterId()).thenReturn(costCenterId);
        when(approvalPolicy.calculateRequiredApprovers(amount)).thenReturn(0);

        mockSave(request);

        service.createApplication(request);

        verify(application).setRequiredApprovals(0);
        verify(application).setStatus(ApplicationStatus.APPROVED);
    }

    @Test
    void shouldReturnPaginatedApplications() {

        Page<InvestmentApplication> repositoryPage = new PageImpl<>(
                List.of(application),
                PageRequest.of(0, 10),
                1);

        when(investmentApplicationRepository
                .findByStatusOrderByCreatedAtDesc(
                        eq(ApplicationStatus.PENDING),
                        eq(PageRequest.of(0, 10))))
                .thenReturn(repositoryPage);

        when(investmentApplicationMapper.toResponse(application)).thenReturn(applicationResponse);

        Page<ApplicationResponse> result = service.getApplications(
                ApplicationStatus.PENDING,
                0,
                10);

        assertThat(result.getContent()).containsExactly(applicationResponse);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getNumber()).isZero();
        assertThat(result.getSize()).isEqualTo(10);

        verify(investmentApplicationRepository)
                .findByStatusOrderByCreatedAtDesc(
                        ApplicationStatus.PENDING,
                        PageRequest.of(0, 10));
    }

    @Test
    void shouldReturnAllApplicationsWhenStatusIsNull() {

        PageRequest pageable = PageRequest.of(0, 10);

        Page<InvestmentApplication> repositoryPage = new PageImpl<>(
                List.of(application),
                pageable,
                1);

        when(investmentApplicationRepository
                .findAllByOrderByCreatedAtDesc(pageable))
                .thenReturn(repositoryPage);

        when(investmentApplicationMapper.toResponse(application))
                .thenReturn(applicationResponse);

        Page<ApplicationResponse> result = service.getApplications(null, 0, 10);

        assertThat(result.getContent()).containsExactly(applicationResponse);
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getNumber()).isZero();
        assertThat(result.getSize()).isEqualTo(10);

        verify(investmentApplicationRepository).findAllByOrderByCreatedAtDesc(pageable);
        verify(investmentApplicationRepository, never())
                .findByStatusOrderByCreatedAtDesc(
                        any(),
                        any());
    }

    @Test
    void shouldReturnEmptyPageWhenNoApplicationsFound() {

        when(investmentApplicationRepository
                .findByStatusOrderByCreatedAtDesc(
                        eq(ApplicationStatus.REJECTED),
                        any(PageRequest.class)))
                .thenReturn(Page.empty(PageRequest.of(0, 10)));

        Page<ApplicationResponse> result = service.getApplications(
                ApplicationStatus.REJECTED,
                0,
                10);

        assertThat(result).isEmpty();
        assertThat(result.getTotalElements()).isZero();

        verifyNoInteractions(investmentApplicationMapper);
    }

    @Test
    void shouldReturnApplicationDetails() {

        ApplicationDetailsResponse details = mock(ApplicationDetailsResponse.class);

        when(investmentApplicationRepository.findById(applicationId)).thenReturn(Optional.of(application));
        when(investmentApplicationMapper.toDetailsResponse(application)).thenReturn(details);

        ApplicationDetailsResponse result = service.getApplicationDetails(applicationId);

        assertThat(result).isSameAs(details);

        verify(investmentApplicationRepository).findById(applicationId);
        verify(investmentApplicationMapper).toDetailsResponse(application);
    }

    @Test
    void shouldThrowWhenApplicationNotFound() {

        when(investmentApplicationRepository.findById(applicationId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getApplicationDetails(applicationId))
                .isInstanceOf(InvestmentApplicationNotFoundException.class);

        verify(investmentApplicationMapper, never()).toDetailsResponse(any());
    }

    private CreateApplicationRequest mockRequest(String currency, BigDecimal amount) {

        CreateApplicationRequest request = mock(CreateApplicationRequest.class);

        lenient().when(request.amount()).thenReturn(amount);
        when(request.currency()).thenReturn(currency);

        return request;
    }

    private void mockSave(CreateApplicationRequest request) {

        when(investmentApplicationMapper.fromCreateRequest(request)).thenReturn(application);
        when(investmentApplicationRepository.save(application)).thenReturn(application);
        when(investmentApplicationMapper.toResponse(application)).thenReturn(applicationResponse);
    }

}
