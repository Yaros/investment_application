package com.example.investment.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.investment.api.dto.response.CategoryResponse;
import com.example.investment.api.dto.response.CostCenterResponse;
import com.example.investment.domain.model.Category;
import com.example.investment.domain.model.CostCenter;
import com.example.investment.infrastructure.persistence.repository.CategoryRepository;
import com.example.investment.infrastructure.persistence.repository.CostCenterRepository;

@ExtendWith(MockitoExtension.class)
class ReferenceDataServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CostCenterRepository costCenterRepository;

    @InjectMocks
    private ReferenceDataService service;

    @Test
    void shouldReturnCategories() {

        UUID id = UUID.randomUUID();

        Category category = new Category();
        category.setId(id);
        category.setName("Software");

        when(categoryRepository.findAll()).thenReturn(List.of(category));

        List<CategoryResponse> result = service.getCategories();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(id);
        assertThat(result.getFirst().name()).isEqualTo("Software");

        verify(categoryRepository).findAll();
    }

    @Test
    void shouldReturnEmptyCategoriesWhenRepositoryIsEmpty() {

        when(categoryRepository.findAll()).thenReturn(List.of());

        List<CategoryResponse> result = service.getCategories();

        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnCostCentersForCategory() {

        UUID categoryId = UUID.randomUUID();
        UUID costCenterId = UUID.randomUUID();

        CostCenter costCenter = new CostCenter();
        costCenter.setId(costCenterId);
        costCenter.setName("IT");

        when(costCenterRepository.findByCategoryId(categoryId)).thenReturn(List.of(costCenter));

        List<CostCenterResponse> result = service.getCostCenters(categoryId);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(costCenterId);
        assertThat(result.getFirst().name()).isEqualTo("IT");

        verify(costCenterRepository).findByCategoryId(categoryId);
    }

    @Test
    void shouldReturnEmptyCostCenterList() {

        UUID categoryId = UUID.randomUUID();

        when(costCenterRepository.findByCategoryId(categoryId)).thenReturn(List.of());

        List<CostCenterResponse> result = service.getCostCenters(categoryId);

        assertThat(result).isEmpty();
    }
}
