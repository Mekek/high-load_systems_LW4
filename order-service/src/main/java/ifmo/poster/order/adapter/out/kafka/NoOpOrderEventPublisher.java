package ifmo.poster.order.adapter.out.kafka;

import ifmo.poster.order.application.port.out.OrderEventPublisher;
import ifmo.poster.order.domain.CustomerOrder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "messaging.kafka.enabled", havingValue = "false")
public class NoOpOrderEventPublisher implements OrderEventPublisher {
    @Override
    public void orderCreated(CustomerOrder order) {
        // Kafka намеренно отключена в тестовом профиле.
    }

    @Override
    public void orderStatusChanged(CustomerOrder order) {
        // Kafka намеренно отключена в тестовом профиле.
    }
}
