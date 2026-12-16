package com.example.investment.domain.model;

import java.time.Instant;
import java.util.UUID;

import com.example.investment.domain.enums.DecisionType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "approval_decision")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalDecision extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "investment_application_id", nullable = false)
    private InvestmentApplication investmentApplication;

    @Column(name = "approver_id ", nullable = false)
    private UUID approverId;

    @Column(name = "approver_name", nullable = false, length = 100)
    private String approverName;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision_type", nullable = false, length = 50)
    private DecisionType decisionType;

    @Column
    private String comment;

    @Column(nullable = false)
    private Instant createdAt;
}
