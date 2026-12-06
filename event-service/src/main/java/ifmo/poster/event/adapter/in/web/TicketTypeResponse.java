package ifmo.poster.event.adapter.in.web;

import java.math.BigDecimal;

public record TicketTypeResponse(
        Long id,
        String typeName,
        BigDecimal price
) {
}
