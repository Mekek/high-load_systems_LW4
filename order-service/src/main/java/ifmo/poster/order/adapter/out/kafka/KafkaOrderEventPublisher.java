package ifmo.poster.order.adapter.out.kafka;

import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.order.application.port.out.OrderEventPublisher;
import ifmo.poster.order.domain.CustomerOrder;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class KafkaOrderEventPublisher implements OrderEventPublisher {
    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public KafkaOrderEventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void orderCreated(CustomerOrder order) {
        publish("ORDER_CREATED", order, "Заказ №" + order.id() + " создан");
    }

    @Override
    public void orderStatusChanged(CustomerOrder order) {
        publish("ORDER_" + order.status().name(), order,
                "Статус заказа №" + order.id() + ": " + order.status());
    }

    private void publish(String type, CustomerOrder order, String message) {
        DomainEvent event = DomainEvent.of(type, order.userId(), Map.of(
                "orderId", order.id(),
                "status", order.status().name(),
                "message", message
        ));
        kafkaTemplate.send(Topics.ORDER_EVENTS, order.userId().toString(), event);
    }
}
