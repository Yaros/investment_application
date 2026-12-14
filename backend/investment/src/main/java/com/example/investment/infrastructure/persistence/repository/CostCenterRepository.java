package com.example.investment.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.investment.domain.model.CostCenter;

public interface CostCenterRepository extends JpaRepository<CostCenter, UUID> {

}
