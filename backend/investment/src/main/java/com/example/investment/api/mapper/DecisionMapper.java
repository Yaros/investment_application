package com.example.investment.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.investment.api.dto.request.SubmitDecisionRequest;
import com.example.investment.api.dto.response.DecisionResponse;
import com.example.investment.domain.model.ApprovalDecision;

@Mapper(componentModel = "spring")
public interface DecisionMapper {

    DecisionResponse toResponse(ApprovalDecision application);

    @Mapping(target = "investmentApplication", ignore = true)
    @Mapping(target = "approverId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    ApprovalDecision toSubmitDecisionRequest(SubmitDecisionRequest request);
}
