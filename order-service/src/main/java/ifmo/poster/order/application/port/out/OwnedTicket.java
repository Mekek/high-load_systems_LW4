package ifmo.poster.order.application.port.out;

import ifmo.poster.order.dto.TicketResponse;

public record OwnedTicket(TicketResponse response, Long ownerId) {
}
