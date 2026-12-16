package com.example.investment.application.port;

import com.example.investment.domain.model.Notification;

public interface NotificationPublisher {
    /** Must throw if delivery failed, so the event stays in the outbox and is retried. */
    void publish(Notification notification);
}
