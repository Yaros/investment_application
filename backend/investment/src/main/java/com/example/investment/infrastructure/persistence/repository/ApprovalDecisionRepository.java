package com.example.investment.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.investment.domain.model.ApprovalDecision;

public interface ApprovalDecisionRepository extends JpaRepository<ApprovalDecision, UUID> {

    boolean existsByInvestmentApplicationIdAndApproverId(UUID applicationId, String approverId);

}
