package ifmo.poster.order.application.port.out;

import ifmo.poster.order.domain.SoldTicket;

public record OwnedTicket(SoldTicket response, Long ownerId) {
}
