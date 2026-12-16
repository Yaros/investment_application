package com.example.investment.api.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.investment.api.dto.response.CategoryResponse;
import com.example.investment.api.dto.response.CostCenterResponse;
import com.example.investment.application.service.ReferenceDataService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class ReferenceDataController {

    private final ReferenceDataService referenceDataService;

    @PreAuthorize("hasRole('REQUESTER')")
    @GetMapping
    public List<CategoryResponse> getCategories() {
        return referenceDataService.getCategories();
    }

    @PreAuthorize("hasRole('REQUESTER')")
    @GetMapping("/{id}/cost-centers")
    public List<CostCenterResponse> getCostCenters(
            @PathVariable UUID id) {

        return referenceDataService.getCostCenters(id);
    }

}
