package ifmo.poster.order.domain;

import ifmo.poster.contracts.enums.TicketStatus;

public record SoldTicket(
        Long id,
        Long orderItemId,
        Long eventId,
        Long ticketTypeId,
        TicketStatus status
) {
}
