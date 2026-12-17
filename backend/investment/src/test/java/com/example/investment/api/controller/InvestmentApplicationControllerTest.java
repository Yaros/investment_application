package com.example.investment.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.investment.api.dto.request.CreateApplicationRequest;
import com.example.investment.api.dto.response.ApplicationDetailsResponse;
import com.example.investment.api.dto.response.ApplicationResponse;
import com.example.investment.api.exception.InvestmentApplicationNotFoundException;
import com.example.investment.application.service.InvestmentApplicationService;
import com.example.investment.domain.enums.ApplicationStatus;
import com.example.investment.security.mock.JwtService;

@WebMvcTest(InvestmentApplicationController.class)
@Import({ InvestmentApplicationService.class, InvestmentApplicationControllerTest.TestConfig.class })
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser(username = "requester1", roles = "REQUESTER")
class InvestmentApplicationControllerTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class TestConfig {
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InvestmentApplicationService applicationService;

    @MockitoBean
    private JwtService jwtService;

    private static final UUID APPLICATION_ID = UUID.fromString("01912345-6789-7000-8000-123456789abc");

    private static final UUID COST_CENTER_ID = UUID.fromString("01912345-6789-7000-8000-987654321abc");

    private static final String ENDPOINT = "/api/applications";

    private ApplicationResponse createResponse() {

        return new ApplicationResponse(
                APPLICATION_ID,
                "New servers",
                "Infrastructure upgrade",
                new BigDecimal("2500.00"),
                "EUR",
                new BigDecimal("2500.00"),
                "PENDING",
                3,
                "requester1",
                "IT Development",
                "Infrastructure",
                Instant.parse("2026-01-01T12:00:00Z"),
                null);
    }

    @Test
    void shouldCreateApplication() throws Exception {

        ApplicationResponse response = createResponse();

        when(applicationService.createApplication(
                any(CreateApplicationRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post(ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "New servers",
                          "description": "Infrastructure upgrade",
                          "amount": 2500.00,
                          "currency": "EUR",
                          "costCenterId": "%s"
                        }
                        """.formatted(COST_CENTER_ID)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id")
                        .value(APPLICATION_ID.toString()))
                .andExpect(jsonPath("$.title")
                        .value("New servers"))
                .andExpect(jsonPath("$.description")
                        .value("Infrastructure upgrade"))
                .andExpect(jsonPath("$.amount")
                        .value(2500.00))
                .andExpect(jsonPath("$.currency")
                        .value("EUR"))
                .andExpect(jsonPath("$.amountEur")
                        .value(2500.00))
                .andExpect(jsonPath("$.status")
                        .value("PENDING"))
                .andExpect(jsonPath("$.requiredApprovals")
                        .value(3))
                .andExpect(jsonPath("$.requesterId")
                        .value("requester1"))
                .andExpect(jsonPath("$.costCenter")
                        .value("IT Development"))
                .andExpect(jsonPath("$.category")
                        .value("Infrastructure"));

        verify(applicationService).createApplication(
                eq(new CreateApplicationRequest(
                        "New servers",
                        "Infrastructure upgrade",
                        "EUR",
                        new BigDecimal("2500.00"),
                        COST_CENTER_ID)));
    }

    @Test
    void shouldReturn400WhenTitleIsMissing() throws Exception {

        mockMvc.perform(post(ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "description": "Infrastructure upgrade",
                          "amount": 2500.00,
                          "currency": "EUR",
                          "costCenterId": "%s"
                        }
                        """.formatted(COST_CENTER_ID)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(applicationService);
    }

    @Test
    void shouldReturn400WhenAmountIsNegative() throws Exception {

        mockMvc.perform(post(ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "New servers",
                          "description": "Infrastructure upgrade",
                          "amount": -100.00,
                          "currency": "EUR",
                          "costCenterId": "%s"
                        }
                        """.formatted(COST_CENTER_ID)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(applicationService);
    }

    @Test
    void shouldReturn400WhenAmountIsZero() throws Exception {

        mockMvc.perform(post(ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "New servers",
                          "description": "Infrastructure upgrade",
                          "amount": 0,
                          "currency": "EUR",
                          "costCenterId": "%s"
                        }
                        """.formatted(COST_CENTER_ID)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(applicationService);
    }

    @Test
    void shouldReturn400WhenTitleIsTooLong() throws Exception {

        String title = "A".repeat(256);

        mockMvc.perform(post(ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "%s",
                          "description": "Infrastructure upgrade",
                          "amount": 2500.00,
                          "currency": "EUR",
                          "costCenterId": "%s"
                        }
                        """.formatted(title, COST_CENTER_ID)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(applicationService);
    }

    @Test
    void shouldReturnApplicationsWithDefaultPagination()
            throws Exception {

        Page<ApplicationResponse> repositoryPage = new PageImpl<>(
                List.of(createResponse()),
                PageRequest.of(0, 20),
                1);

        when(applicationService.getApplications(
                null, 0, 20))
                .thenReturn(repositoryPage);

        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id")
                        .value(APPLICATION_ID.toString()))
                .andExpect(jsonPath("$.content[0].status")
                        .value("PENDING"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        verify(applicationService)
                .getApplications(null, 0, 20);
    }

    @Test
    void shouldReturnFilteredApplicationsWithPagination()
            throws Exception {

        Page<ApplicationResponse> repositoryPage = new PageImpl<>(
                List.of(),
                PageRequest.of(2, 5),
                0);

        when(applicationService.getApplications(
                ApplicationStatus.APPROVED, 2, 5))
                .thenReturn(repositoryPage);

        mockMvc.perform(get(ENDPOINT)
                .param("status", "APPROVED")
                .param("page", "2")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.size").value(5));

        verify(applicationService)
                .getApplications(ApplicationStatus.APPROVED, 2, 5);
    }

    @Test
    void shouldReturn400ForInvalidStatus() throws Exception {

        mockMvc.perform(get(ENDPOINT)
                .param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(applicationService);
    }

    @Test
    void shouldReturn400WhenPageIsNotNumeric() throws Exception {

        mockMvc.perform(get(ENDPOINT)
                .param("page", "invalid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(applicationService);
    }

    @Test
    void shouldReturnApplicationDetails() throws Exception {

        ApplicationDetailsResponse details = new ApplicationDetailsResponse(
                APPLICATION_ID,
                "New servers",
                "Infrastructure upgrade",
                new BigDecimal("2500.00"),
                "EUR",
                new BigDecimal("2500.00"),
                "PENDING",
                3,
                "requester1",
                "IT Development",
                "Infrastructure",
                Instant.parse("2026-01-01T12:00:00Z"),
                null,
                List.of());

        when(applicationService.getApplicationDetails(APPLICATION_ID))
                .thenReturn(details);

        mockMvc.perform(get(ENDPOINT + "/{id}", APPLICATION_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(APPLICATION_ID.toString()))
                .andExpect(jsonPath("$.title")
                        .value("New servers"))
                .andExpect(jsonPath("$.status")
                        .value("PENDING"))
                .andExpect(jsonPath("$.requiredApprovals")
                        .value(3))
                .andExpect(jsonPath("$.decisions").isArray())
                .andExpect(jsonPath("$.decisions").isEmpty());

        verify(applicationService)
                .getApplicationDetails(APPLICATION_ID);
    }

    @Test
    void shouldReturn400ForInvalidApplicationId() throws Exception {

        mockMvc.perform(get(ENDPOINT + "/{id}", "invalid-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(applicationService);
    }

    @Test
    void shouldReturn404WhenApplicationNotFound() throws Exception {

        UUID unknownId = UUID.randomUUID();

        when(applicationService.getApplicationDetails(unknownId))
                .thenThrow(
                        new InvestmentApplicationNotFoundException(unknownId));

        mockMvc.perform(get(ENDPOINT + "/{id}", unknownId))
                .andExpect(status().isNotFound());

        verify(applicationService)
                .getApplicationDetails(unknownId);
    }

    @Test
    @WithMockUser(username = "approver1", roles = "APPROVER")
    void shouldAllowApproverToGetApplications() throws Exception {

        when(applicationService.getApplications(
                null, 0, 20))
                .thenReturn(Page.empty(PageRequest.of(0, 20)));

        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk());

        verify(applicationService)
                .getApplications(null, 0, 20);
    }

    @Test
    @WithMockUser(username = "approver1", roles = "APPROVER")
    void shouldNotAllowApproverToCreateApplication() throws Exception {

        mockMvc.perform(post(ENDPOINT)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "title": "New servers",
                          "description": "Infrastructure upgrade",
                          "amount": 2500.00,
                          "currency": "EUR",
                          "costCenterId": "%s"
                        }
                        """.formatted(COST_CENTER_ID)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(applicationService);
    }

    @Test
    void shouldReturnAllApplicationsWhenStatusIsNotProvided()
            throws Exception {

        when(applicationService.getApplications(null, 0, 20))
                .thenReturn(Page.empty(PageRequest.of(0, 20)));

        mockMvc.perform(get(ENDPOINT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty());

        verify(applicationService)
                .getApplications(null, 0, 20);
    }

}
