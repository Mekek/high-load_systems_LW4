package ifmo.poster.order.domain;

import java.util.List;

public record OrderDraft(Long userId, List<OrderItemDraft> items) {
}
