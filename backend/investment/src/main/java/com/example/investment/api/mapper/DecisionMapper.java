package com.example.investment.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.investment.api.dto.response.DecisionResponse;
import com.example.investment.domain.model.ApprovalDecision;

@Mapper(componentModel = "spring")
interface DecisionMapper {

    DecisionResponse toResponse(ApprovalDecision application);
}
