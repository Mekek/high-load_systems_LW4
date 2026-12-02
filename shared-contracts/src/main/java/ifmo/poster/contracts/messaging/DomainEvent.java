package ifmo.poster.contracts.messaging;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record DomainEvent(
        UUID eventId,
        String eventType,
        Instant occurredAt,
        Long userId,
        Map<String, Object> payload
) {
    public DomainEvent {
        payload = Map.copyOf(payload);
    }

    public static DomainEvent of(String eventType, Long userId, Map<String, Object> payload) {
        return new DomainEvent(UUID.randomUUID(), eventType, Instant.now(), userId, payload);
    }
}
