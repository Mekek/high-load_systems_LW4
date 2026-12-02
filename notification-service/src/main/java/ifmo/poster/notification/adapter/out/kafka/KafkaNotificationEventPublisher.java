package ifmo.poster.notification.adapter.out.kafka;

import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.notification.application.port.out.NotificationEventPublisher;
import ifmo.poster.notification.domain.Notification;
import java.util.Map;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaNotificationEventPublisher implements NotificationEventPublisher {
    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public KafkaNotificationEventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void notificationCreated(Notification notification) {
        kafkaTemplate.send(Topics.NOTIFICATION_EVENTS, notification.userId().toString(),
                DomainEvent.of("NOTIFICATION_CREATED", notification.userId(), Map.of(
                        "notificationId", notification.id(),
                        "message", notification.title()
                )));
    }
}
