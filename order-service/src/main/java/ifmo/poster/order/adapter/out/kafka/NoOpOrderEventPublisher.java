package ifmo.poster.order.adapter.out.kafka;

import ifmo.poster.order.application.port.out.OrderEventPublisher;
import ifmo.poster.order.dto.OrderResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.kafka.enabled", havingValue = "false")
public class NoOpOrderEventPublisher implements OrderEventPublisher {
    @Override
    public void orderCreated(OrderResponse order) {
        // Kafka намеренно отключена в тестовом профиле.
    }

    @Override
    public void orderStatusChanged(OrderResponse order) {
        // Kafka намеренно отключена в тестовом профиле.
    }
}
