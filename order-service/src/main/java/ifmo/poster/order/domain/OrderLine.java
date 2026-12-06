package ifmo.poster.order.domain;

import java.math.BigDecimal;
import java.util.List;

public record OrderLine(
        Long id,
        Long eventId,
        Long ticketTypeId,
        int quantity,
        BigDecimal price,
        String reservationId,
        List<SoldTicket> tickets
) {
}
