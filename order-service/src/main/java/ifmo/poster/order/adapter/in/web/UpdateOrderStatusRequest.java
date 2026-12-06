package ifmo.poster.order.adapter.in.web;

import ifmo.poster.contracts.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(
        @NotNull OrderStatus status
) {
}
