package com.example.investment.application.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.investment.api.dto.response.CategoryResponse;
import com.example.investment.api.dto.response.CostCenterResponse;
import com.example.investment.infrastructure.persistence.repository.CategoryRepository;
import com.example.investment.infrastructure.persistence.repository.CostCenterRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReferenceDataService {

    private final CategoryRepository categoryRepository;
    private final CostCenterRepository costCenterRepository;

    public List<CategoryResponse> getCategories() {
        return categoryRepository.findAll().stream()
                .map(category -> new CategoryResponse(category.getId(), category.getName()))
                .toList();
    }

    public List<CostCenterResponse> getCostCenters(UUID id) {
        return costCenterRepository.findByCategoryId(id).stream()
                .map(costCenter -> new CostCenterResponse(costCenter.getId(), costCenter.getName()))
                .toList();
    }

}
