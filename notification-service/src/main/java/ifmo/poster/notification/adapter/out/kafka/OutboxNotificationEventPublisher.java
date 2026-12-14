package ifmo.poster.notification.adapter.out.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.notification.adapter.out.persistence.OutboxEventEntity;
import ifmo.poster.notification.adapter.out.persistence.OutboxEventRepository;
import ifmo.poster.notification.application.port.out.NotificationEventPublisher;
import ifmo.poster.notification.domain.Notification;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class OutboxNotificationEventPublisher implements NotificationEventPublisher {

    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OutboxNotificationEventPublisher(
            OutboxEventRepository outboxRepository,
            ObjectMapper objectMapper
    ) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void notificationCreated(Notification notification) {
        DomainEvent event = DomainEvent.of("NOTIFICATION_CREATED", notification.userId(), Map.of(
                "notificationId", notification.id(),
                "message", notification.title()
        ));
        String payload = serialize(event);
        outboxRepository.save(OutboxEventEntity.pending(
                event.eventId(),
                Topics.NOTIFICATION_EVENTS,
                notification.userId().toString(),
                event.eventType(),
                payload,
                Instant.now()
        ));
    }

    private String serialize(DomainEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Не удалось сериализовать DomainEvent для outbox", ex);
        }
    }
}
