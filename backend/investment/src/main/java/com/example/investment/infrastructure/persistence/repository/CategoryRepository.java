package com.example.investment.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.investment.domain.model.Category;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

}
