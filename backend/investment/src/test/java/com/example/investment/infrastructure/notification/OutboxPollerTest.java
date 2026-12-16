package com.example.investment.infrastructure.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.example.investment.application.port.NotificationPublisher;
import com.example.investment.domain.enums.ApplicationStatus;
import com.example.investment.domain.enums.EventType;
import com.example.investment.domain.model.Notification;
import com.example.investment.domain.model.OutboxEvent;
import com.example.investment.infrastructure.persistence.repository.OutboxEventRepository;

import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@ActiveProfiles("test-containers-flyway")
@Import({ OutboxPoller.class, OutboxPollerTest.TestConfig.class })
@Transactional(TxType.NOT_SUPPORTED)
class OutboxPollerTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    @TestConfiguration
    static class TestConfig {
        @Bean
        Clock clock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    @MockitoBean
    NotificationPublisher publisher;

    @Autowired
    OutboxPoller poller;
    @Autowired
    OutboxEventRepository repository;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    void publishesPendingEventAndMarksItSent() {
        OutboxEvent event = repository.save(pendingEvent(UUID.randomUUID(), NOW.minusSeconds(60)));

        poller.poll();

        verify(publisher).publish(event.getPayload());
        assertThat(repository.findById(event.getId()).orElseThrow().getSentAt()).isEqualTo(NOW);
    }

    @Test
    void keepsEventPendingWhenPublishingFailsAndDeliversItOnNextPoll() {
        OutboxEvent event = repository.save(pendingEvent(UUID.randomUUID(), NOW.minusSeconds(60)));
        doThrow(new IllegalStateException("broker down")).when(publisher).publish(any());

        poller.poll();

        assertThat(repository.findById(event.getId()).orElseThrow().getSentAt()).isNull();

        doNothing().when(publisher).publish(any());
        poller.poll();

        assertThat(repository.findById(event.getId()).orElseThrow().getSentAt()).isEqualTo(NOW);
        verify(publisher, times(2)).publish(event.getPayload());
    }

    @Test
    void failingEventDoesNotRollBackOtherEventsInBatch() {
        UUID failingApplicationId = UUID.randomUUID();
        // older polled first
        OutboxEvent failing = repository.save(pendingEvent(failingApplicationId, NOW.minusSeconds(120)));
        OutboxEvent healthy = repository.save(pendingEvent(UUID.randomUUID(), NOW.minusSeconds(60)));

        doThrow(new IllegalStateException("poison event"))
                .when(publisher).publish(argThat(n -> n.applicationId().equals(failingApplicationId)));

        poller.poll();

        assertThat(repository.findById(failing.getId()).orElseThrow().getSentAt()).isNull();
        assertThat(repository.findById(healthy.getId()).orElseThrow().getSentAt()).isEqualTo(NOW);
    }

    private static OutboxEvent pendingEvent(UUID applicationId, Instant createdAt) {
        Notification payload = new Notification(applicationId, UUID.randomUUID(), ApplicationStatus.APPROVED,
                new BigDecimal("1500.00"), "EUR", new BigDecimal("1500.00"));
        return OutboxEvent.builder()
                .applicationId(applicationId)
                .eventType(EventType.INVESTMENT_APPLICATION_APPROVED)
                .payload(payload)
                .createdAt(createdAt)
                .build();
    }
}
