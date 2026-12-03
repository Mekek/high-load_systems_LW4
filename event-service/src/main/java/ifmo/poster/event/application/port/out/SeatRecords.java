package ifmo.poster.event.application.port.out;

import ifmo.poster.event.domain.Seat;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface SeatRecords {

    Mono<Seat> save(Seat seat);

    Flux<Seat> findByReservationId(String reservationId);

    Flux<Seat> findAvailableForUpdate(Long eventId, Long ticketTypeId, int limit);

    Flux<Seat> findPaged(Long eventId, Long ticketTypeId, int limit, long offset);

    Mono<Long> countPaged(Long eventId, Long ticketTypeId);

    Flux<Seat> findAvailablePaged(Long eventId, Long ticketTypeId, int limit, long offset);

    Mono<Long> countAvailable(Long eventId, Long ticketTypeId);
}
