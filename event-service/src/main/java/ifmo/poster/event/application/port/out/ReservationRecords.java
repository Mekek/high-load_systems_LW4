package ifmo.poster.event.application.port.out;

import ifmo.poster.event.domain.TicketReservation;
import reactor.core.publisher.Mono;

public interface ReservationRecords {

    Mono<TicketReservation> save(TicketReservation reservation);

    Mono<TicketReservation> findByPublicId(String publicId);
}
