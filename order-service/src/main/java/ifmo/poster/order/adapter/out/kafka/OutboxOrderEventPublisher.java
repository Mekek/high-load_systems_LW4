package ifmo.poster.order.adapter.out.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.order.adapter.out.persistence.OutboxEventEntity;
import ifmo.poster.order.adapter.out.persistence.OutboxEventRepository;
import ifmo.poster.order.application.port.out.OrderEventPublisher;
import ifmo.poster.order.domain.CustomerOrder;
import java.time.Instant;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxOrderEventPublisher implements OrderEventPublisher {

    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OutboxOrderEventPublisher(
            OutboxEventRepository outboxRepository,
            ObjectMapper objectMapper
    ) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void orderCreated(CustomerOrder order) {
        enqueue("ORDER_CREATED", order, "Заказ №" + order.id() + " создан");
    }

    @Override
    public void orderStatusChanged(CustomerOrder order) {
        enqueue("ORDER_" + order.status().name(), order,
                "Статус заказа №" + order.id() + ": " + order.status());
    }

    private void enqueue(String type, CustomerOrder order, String message) {
        DomainEvent event = DomainEvent.of(type, order.userId(), Map.of(
                "orderId", order.id(),
                "status", order.status().name(),
                "message", message
        ));
        String payload = serialize(event);
        outboxRepository.save(OutboxEventEntity.pending(
                event.eventId(),
                Topics.ORDER_EVENTS,
                order.userId().toString(),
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
