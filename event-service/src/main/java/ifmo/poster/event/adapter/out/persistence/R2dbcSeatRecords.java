package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.SeatRecords;
import ifmo.poster.event.domain.Seat;
import ifmo.poster.event.adapter.out.persistence.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcSeatRecords implements SeatRecords {

    private final SeatRepository seats;

    @Override
    public Mono<Seat> save(Seat seat) {
        var row = PersistenceCopies.copy(seat, ifmo.poster.event.adapter.out.persistence.entity.Seat::new);
        return PersistenceCopies.map(seats.save(row), Seat::new);
    }

    @Override
    public Flux<Seat> findByReservationId(String reservationId) {
        return PersistenceCopies.map(seats.findByReservationId(reservationId), Seat::new);
    }

    @Override
    public Flux<Seat> findAvailableForUpdate(Long eventId, Long ticketTypeId, int limit) {
        return PersistenceCopies.map(seats.findAvailableForUpdate(eventId, ticketTypeId, limit), Seat::new);
    }

    @Override
    public Flux<Seat> findPaged(Long eventId, Long ticketTypeId, int limit, long offset) {
        return PersistenceCopies.map(seats.findPaged(eventId, ticketTypeId, limit, offset), Seat::new);
    }

    @Override
    public Mono<Long> countPaged(Long eventId, Long ticketTypeId) {
        return seats.countPaged(eventId, ticketTypeId);
    }

    @Override
    public Flux<Seat> findAvailablePaged(Long eventId, Long ticketTypeId, int limit, long offset) {
        return PersistenceCopies.map(seats.findAvailablePaged(eventId, ticketTypeId, limit, offset), Seat::new);
    }

    @Override
    public Mono<Long> countAvailable(Long eventId, Long ticketTypeId) {
        return seats.countAvailable(eventId, ticketTypeId);
    }
}
