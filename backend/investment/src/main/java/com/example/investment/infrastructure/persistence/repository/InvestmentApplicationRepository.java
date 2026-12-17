package com.example.investment.infrastructure.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.example.investment.domain.enums.ApplicationStatus;
import com.example.investment.domain.model.InvestmentApplication;

import jakarta.persistence.LockModeType;

public interface InvestmentApplicationRepository extends JpaRepository<InvestmentApplication, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ia FROM InvestmentApplication ia  WHERE ia.id = :id")
    Optional<InvestmentApplication> findByIdForUpdate(UUID id);

    Page<InvestmentApplication> findByStatusOrderByCreatedAtDesc(ApplicationStatus status, Pageable pageable);

    Page<InvestmentApplication> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
