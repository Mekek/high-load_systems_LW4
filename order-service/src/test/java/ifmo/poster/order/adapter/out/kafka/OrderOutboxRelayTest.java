package ifmo.poster.order.adapter.out.kafka;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.order.adapter.out.persistence.OutboxEventEntity;
import ifmo.poster.order.adapter.out.persistence.OutboxEventStore;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

class OrderOutboxRelayTest {

    @SuppressWarnings("unchecked")
    @Test
    void publishesClaimedBatchAndMarksAsSent() throws Exception {
        OutboxEventStore store = mock(OutboxEventStore.class);
        KafkaTemplate<String, DomainEvent> kafkaTemplate = mock(KafkaTemplate.class);
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

        DomainEvent event = DomainEvent.of("ORDER_CREATED", 55L, Map.of("orderId", 100L));
        OutboxEventEntity entity = OutboxEventEntity.pending(
                event.eventId(), Topics.ORDER_EVENTS, "55", event.eventType(),
                objectMapper.writeValueAsString(event), Instant.now());

        when(store.claimBatch(100, 30)).thenReturn(List.of(entity));
        when(kafkaTemplate.send(eq(Topics.ORDER_EVENTS), eq("55"), any(DomainEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        OrderOutboxRelay relay = new OrderOutboxRelay(store, kafkaTemplate, objectMapper, 100, 30, 10, 5);
        relay.relay();

        verify(store).markAsSent(List.of(event.eventId()));
    }

    @SuppressWarnings("unchecked")
    @Test
    void schedulesRetryWhenKafkaSendFails() throws Exception {
        OutboxEventStore store = mock(OutboxEventStore.class);
        KafkaTemplate<String, DomainEvent> kafkaTemplate = mock(KafkaTemplate.class);
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

        DomainEvent event = DomainEvent.of("ORDER_CREATED", 55L, Map.of("orderId", 100L));
        OutboxEventEntity entity = OutboxEventEntity.pending(
                event.eventId(), Topics.ORDER_EVENTS, "55", event.eventType(),
                objectMapper.writeValueAsString(event), Instant.now());

        when(store.claimBatch(100, 30)).thenReturn(List.of(entity));
        when(kafkaTemplate.send(eq(Topics.ORDER_EVENTS), eq("55"), any(DomainEvent.class)))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));

        OrderOutboxRelay relay = new OrderOutboxRelay(store, kafkaTemplate, objectMapper, 100, 30, 10, 5);
        relay.relay();

        verify(store).scheduleRetry(eq(event.eventId()), eq(10), any());
    }
}
