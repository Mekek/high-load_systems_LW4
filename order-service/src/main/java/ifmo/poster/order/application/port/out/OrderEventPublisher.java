package ifmo.poster.order.application.port.out;

import ifmo.poster.order.domain.CustomerOrder;

public interface OrderEventPublisher {
    void orderCreated(CustomerOrder order);
    void orderStatusChanged(CustomerOrder order);
}
