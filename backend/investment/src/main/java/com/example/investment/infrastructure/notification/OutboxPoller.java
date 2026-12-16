package com.example.investment.infrastructure.notification;

import java.time.Clock;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.investment.application.port.NotificationPublisher;
import com.example.investment.domain.model.OutboxEvent;
import com.example.investment.infrastructure.persistence.repository.OutboxEventRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class OutboxPoller {

    private final OutboxEventRepository repository;
    private final NotificationPublisher publisher;
    private final Clock clock;

    public OutboxPoller(OutboxEventRepository repository, NotificationPublisher publisher, Clock clock) {
        this.repository = repository;
        this.publisher = publisher;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval:PT5S}")
    @Transactional
    public void poll() {
        for (OutboxEvent event : repository.findTop50BySentAtIsNullOrderByCreatedAtAsc()) {
            try {
                publisher.publish(event.getPayload());
                event.setSentAt(clock.instant()); // dirty checking flushes on commit
            } catch (Exception ex) {
                log.warn("Failed to publish outbox event {}, will retry", event.getId(), ex);
            }
        }
    }
}
