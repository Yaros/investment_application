package com.example.investment.infrastructure.notification;

import org.springframework.stereotype.Service;

import com.example.investment.application.port.NotificationPublisher;
import com.example.investment.domain.model.Notification;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class LoggingNotificationPublisher implements NotificationPublisher {

    @Override
    public void publish(Notification n) {
        log.info("Application {} reached final status {} (requester {})",
                n.applicationId(), n.status(), n.requesterId());
    }

}
