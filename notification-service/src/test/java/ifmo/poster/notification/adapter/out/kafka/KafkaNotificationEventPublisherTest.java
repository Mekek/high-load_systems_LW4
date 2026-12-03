package ifmo.poster.notification.adapter.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.notification.domain.Notification;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

class KafkaNotificationEventPublisherTest {

    @Test
    void publishesCreatedNotification() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, DomainEvent> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaNotificationEventPublisher publisher = new KafkaNotificationEventPublisher(kafkaTemplate);
        Notification notification = new Notification(
                15L, UUID.randomUUID(), 4L, "Заказ создан", "Сообщение", false, Instant.now());

        publisher.notificationCreated(notification);

        ArgumentCaptor<DomainEvent> captor = ArgumentCaptor.forClass(DomainEvent.class);
        verify(kafkaTemplate).send(eq(Topics.NOTIFICATION_EVENTS), eq("4"), captor.capture());
        assertThat(captor.getValue().eventType()).isEqualTo("NOTIFICATION_CREATED");
        assertThat(captor.getValue().userId()).isEqualTo(4L);
        assertThat(captor.getValue().payload()).containsEntry("notificationId", 15L)
                .containsEntry("message", "Заказ создан");
    }
}
