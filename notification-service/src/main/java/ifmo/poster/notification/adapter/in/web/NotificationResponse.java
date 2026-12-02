package ifmo.poster.notification.adapter.in.web;

import ifmo.poster.notification.domain.Notification;
import java.time.Instant;

public record NotificationResponse(Long id, Long userId, String title, String message,
                                   boolean read, Instant createdAt) {
    static NotificationResponse from(Notification value) {
        return new NotificationResponse(value.id(), value.userId(), value.title(), value.message(),
                value.read(), value.createdAt());
    }
}
