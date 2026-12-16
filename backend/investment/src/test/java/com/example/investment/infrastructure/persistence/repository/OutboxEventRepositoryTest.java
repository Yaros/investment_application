package com.example.investment.infrastructure.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.example.investment.domain.enums.ApplicationStatus;
import com.example.investment.domain.enums.EventType;
import com.example.investment.domain.model.Notification;
import com.example.investment.domain.model.OutboxEvent;
import com.fasterxml.uuid.Generators;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ActiveProfiles("test-containers-flyway")
public class OutboxEventRepositoryTest {

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndLoadOutboxEvent() {
        // given
        OutboxEvent outboxEvent = createOutboxEvent();
        entityManager.persist(outboxEvent);
        entityManager.flush();

        // when
        OutboxEvent loadedOutboxEvent = outboxEventRepository.findById(outboxEvent.getId()).orElse(null);

        // then
        assertEquals(outboxEvent.getId(), loadedOutboxEvent.getId());
        assertEquals(outboxEvent.getEventType(), loadedOutboxEvent.getEventType());
        assertEquals(outboxEvent.getPayload(), loadedOutboxEvent.getPayload());
        assertEquals(outboxEvent, loadedOutboxEvent);
    }

    private OutboxEvent createOutboxEvent() {

        Notification notification = new Notification(Generators.timeBasedEpochGenerator().generate(),
                Generators.timeBasedEpochGenerator().generate(),
                ApplicationStatus.APPROVED,
                BigDecimal.valueOf(100),
                "EUR",
                BigDecimal.valueOf(100));

        Instant instant = Instant.parse("2026-01-01T00:00:00Z");

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setApplicationId(Generators.timeBasedEpochGenerator().generate());
        outboxEvent.setEventType(EventType.INVESTMENT_APPLICATION_APPROVED);
        outboxEvent.setPayload(notification);
        outboxEvent.setCreatedAt(instant);
        outboxEvent.setSentAt(instant);

        return outboxEvent;
    }

}
