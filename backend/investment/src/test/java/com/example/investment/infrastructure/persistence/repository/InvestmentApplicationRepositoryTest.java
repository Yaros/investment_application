package com.example.investment.infrastructure.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.example.investment.domain.enums.ApplicationStatus;
import com.example.investment.domain.model.Category;
import com.example.investment.domain.model.CostCenter;
import com.example.investment.domain.model.InvestmentApplication;
import com.fasterxml.uuid.Generators;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ActiveProfiles("test-containers-flyway")
class InvestmentApplicationRepositoryTest {

    @Autowired
    private InvestmentApplicationRepository investmentApplicationRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldReturnInvestmentApplicationsSortedByCreatedAtDesc() {
        // given
        Category category = new Category();
        category.setId(Generators.timeBasedEpochGenerator().generate());
        category.setName("Technology");
        entityManager.persist(category);

        CostCenter costCenter = new CostCenter();
        costCenter.setId(Generators.timeBasedEpochGenerator().generate());
        costCenter.setName("IT");
        costCenter.setCategory(category);
        entityManager.persist(costCenter);

        entityManager.persist(createInvestmentApplication(costCenter, "Title 1", ApplicationStatus.PENDING,
                Instant.parse("2026-01-01T00:00:00Z")));
        entityManager.persist(createInvestmentApplication(costCenter, "Title 2", ApplicationStatus.PENDING,
                Instant.parse("2026-01-02T00:00:00Z")));
        entityManager.flush();

        Pageable pageable = PageRequest.of(0, 10);

        // when
        Page<InvestmentApplication> result = investmentApplicationRepository.findByStatusOrderByCreatedAtDesc(
                ApplicationStatus.PENDING,
                pageable);

        // then
        List<InvestmentApplication> content = result.getContent();

        assertEquals(2, content.size());

        // newest first (DESC)
        assertEquals("Title 2", content.get(0).getTitle());
        assertEquals("Title 1", content.get(1).getTitle());
    }

    private InvestmentApplication createInvestmentApplication(CostCenter costCenter, String title,
            ApplicationStatus status, Instant createdAt) {
        InvestmentApplication investmentApplication = new InvestmentApplication();
        investmentApplication.setId(Generators.timeBasedEpochGenerator().generate());
        investmentApplication.setTitle(title);
        investmentApplication.setDescription("Description for " + title);
        investmentApplication.setAmount(BigDecimal.valueOf(100));
        investmentApplication.setCurrency(Currency.getInstance("EUR"));
        investmentApplication.setAmountEur(BigDecimal.valueOf(100));
        investmentApplication.setStatus(status);
        investmentApplication.setRequesterId(Generators.timeBasedEpochGenerator().generate());
        investmentApplication.setRequesterName("Requester for " + title);
        investmentApplication.setCostCenter(costCenter);
        investmentApplication.setCreatedAt(createdAt);
        investmentApplication.setUpdatedAt(createdAt);
        return investmentApplication;
    }

}
