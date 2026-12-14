package ifmo.poster.notification.adapter.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.notification.adapter.out.persistence.OutboxEventEntity;
import ifmo.poster.notification.adapter.out.persistence.OutboxEventRepository;
import ifmo.poster.notification.adapter.out.persistence.OutboxStatus;
import ifmo.poster.notification.domain.Notification;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class OutboxNotificationEventPublisherTest {

    @Test
    void savesPendingOutboxEventWithSerializedDomainEvent() throws Exception {
        OutboxEventRepository repository = mock(OutboxEventRepository.class);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

        OutboxNotificationEventPublisher publisher = new OutboxNotificationEventPublisher(repository, objectMapper);
        Notification notification = new Notification(10L, UUID.randomUUID(), 42L, "Заказ создан", "msg", false, Instant.now());

        publisher.notificationCreated(notification);

        ArgumentCaptor<OutboxEventEntity> captor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(repository).save(captor.capture());
        OutboxEventEntity saved = captor.getValue();
        assertThat(saved.getTopic()).isEqualTo(Topics.NOTIFICATION_EVENTS);
        assertThat(saved.getPartitionKey()).isEqualTo("42");
        assertThat(saved.getEventType()).isEqualTo("NOTIFICATION_CREATED");
        assertThat(saved.getStatus()).isEqualTo(OutboxStatus.PENDING);

        DomainEvent decoded = objectMapper.readValue(saved.getPayload(), DomainEvent.class);
        assertThat(decoded.eventId()).isEqualTo(saved.getId());
        assertThat(decoded.userId()).isEqualTo(42L);
    }
}
