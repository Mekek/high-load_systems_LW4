package ifmo.poster.notification.domain;

import java.time.Instant;
import java.util.UUID;

public record Notification(
        Long id,
        UUID sourceEventId,
        Long userId,
        String title,
        String message,
        boolean read,
        Instant createdAt
) {
    public Notification markRead() {
        return new Notification(id, sourceEventId, userId, title, message, true, createdAt);
    }
}
