package com.example.investment.api.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.investment.api.dto.response.CategoryResponse;
import com.example.investment.api.dto.response.CostCenterResponse;
import com.example.investment.application.service.ReferenceDataService;
import com.example.investment.security.mock.JwtService;

@WebMvcTest(ReferenceDataController.class)
@AutoConfigureMockMvc(addFilters = false)
class ReferenceDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReferenceDataService referenceDataService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void shouldReturnCategories() throws Exception {

        UUID categoryId = UUID.randomUUID();

        when(referenceDataService.getCategories())
                .thenReturn(List.of(
                        new CategoryResponse(
                                categoryId,
                                "Software")));

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id")
                        .value(categoryId.toString()))
                .andExpect(jsonPath("$[0].name")
                        .value("Software"));

        verify(referenceDataService)
                .getCategories();
    }

    @Test
    void shouldReturnCostCentersForCategory() throws Exception {

        UUID categoryId = UUID.randomUUID();
        UUID costCenterId = UUID.randomUUID();

        when(referenceDataService.getCostCenters(categoryId))
                .thenReturn(List.of(
                        new CostCenterResponse(
                                costCenterId,
                                "IT")));

        mockMvc.perform(
                get("/api/categories/{id}/cost-centers",
                        categoryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id")
                        .value(costCenterId.toString()))
                .andExpect(jsonPath("$[0].name")
                        .value("IT"));

        verify(referenceDataService)
                .getCostCenters(categoryId);
    }

    @Test
    void shouldReturnEmptyCategoriesList() throws Exception {

        when(referenceDataService.getCategories())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturn400ForInvalidUuid() throws Exception {

        mockMvc.perform(
                get("/api/categories/invalid/cost-centers"))
                .andExpect(status().isBadRequest());
    }
}
