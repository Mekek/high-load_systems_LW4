package ifmo.poster.order.application.port.out;

import ifmo.poster.order.dto.OrderResponse;

public interface OrderEventPublisher {
    void orderCreated(OrderResponse order);
    void orderStatusChanged(OrderResponse order);
}
