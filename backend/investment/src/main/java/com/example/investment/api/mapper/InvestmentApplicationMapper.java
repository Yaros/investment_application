package com.example.investment.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.investment.api.dto.request.CreateApplicationRequest;
import com.example.investment.api.dto.response.ApplicationDetailsResponse;
import com.example.investment.api.dto.response.ApplicationResponse;
import com.example.investment.domain.model.InvestmentApplication;

@Mapper(componentModel = "spring", uses = DecisionMapper.class)
public interface InvestmentApplicationMapper {

    @Mapping(target = "costCenter", source = "costCenter.name")
    @Mapping(target = "category", source = "costCenter.category.name")
    ApplicationResponse toResponse(InvestmentApplication application);

    @Mapping(target = "costCenter", source = "costCenter.name")
    @Mapping(target = "category", source = "costCenter.category.name")
    @Mapping(target = "decisions", source = "approvalDecisions")
    ApplicationDetailsResponse toDetailsResponse(InvestmentApplication application);

    @Mapping(target = "amountEur", ignore = true)
    @Mapping(target = "status", constant = "PENDING")
    @Mapping(target = "requesterId", ignore = true)
    @Mapping(target = "requesterName", ignore = true)
    @Mapping(target = "costCenter", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "approvalDecisions", ignore = true)
    InvestmentApplication fromCreateRequest(CreateApplicationRequest request);
}
