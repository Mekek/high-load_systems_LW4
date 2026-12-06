package ifmo.poster.order.domain;

import ifmo.poster.contracts.enums.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;

public record CustomerOrder(
        Long id,
        Long userId,
        OrderStatus status,
        LocalDateTime createdAt,
        List<OrderLine> items
) {
}
