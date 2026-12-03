package ifmo.poster.event.application.port.out;

import ifmo.poster.event.domain.TicketReservationHold;
import reactor.core.publisher.Mono;

public interface ReservationHoldRecords {

    Mono<TicketReservationHold> save(TicketReservationHold hold);
}
