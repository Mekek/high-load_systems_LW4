package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.SeatRecords;
import ifmo.poster.event.domain.Seat;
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
        return seats.save(toRow(seat)).map(R2dbcSeatRecords::toDomain);
    }

    @Override
    public Flux<Seat> findByReservationId(String reservationId) {
        return seats.findByReservationId(reservationId).map(R2dbcSeatRecords::toDomain);
    }

    @Override
    public Flux<Seat> findAvailableForUpdate(Long eventId, Long ticketTypeId, int limit) {
        return seats.findAvailableForUpdate(eventId, ticketTypeId, limit).map(R2dbcSeatRecords::toDomain);
    }

    @Override
    public Flux<Seat> findPaged(Long eventId, Long ticketTypeId, int limit, long offset) {
        return seats.findPaged(eventId, ticketTypeId, limit, offset).map(R2dbcSeatRecords::toDomain);
    }

    @Override
    public Mono<Long> countPaged(Long eventId, Long ticketTypeId) {
        return seats.countPaged(eventId, ticketTypeId);
    }

    @Override
    public Flux<Seat> findAvailablePaged(Long eventId, Long ticketTypeId, int limit, long offset) {
        return seats.findAvailablePaged(eventId, ticketTypeId, limit, offset).map(R2dbcSeatRecords::toDomain);
    }

    @Override
    public Mono<Long> countAvailable(Long eventId, Long ticketTypeId) {
        return seats.countAvailable(eventId, ticketTypeId);
    }

    private static ifmo.poster.event.adapter.out.persistence.entity.Seat toRow(Seat seat) {
        var row = new ifmo.poster.event.adapter.out.persistence.entity.Seat();
        row.setId(seat.getId());
        row.setTicketId(seat.getTicketId());
        row.setEventId(seat.getEventId());
        row.setTicketTypeId(seat.getTicketTypeId());
        row.setReservationId(seat.getReservationId());
        row.setRow(seat.getRow());
        row.setNumber(seat.getNumber());
        row.setSectorName(seat.getSectorName());
        row.setXCoordinate(seat.getXCoordinate());
        row.setYCoordinate(seat.getYCoordinate());
        return row;
    }

    private static Seat toDomain(ifmo.poster.event.adapter.out.persistence.entity.Seat row) {
        return Seat.restore(
                row.getId(),
                row.getTicketId(),
                row.getEventId(),
                row.getTicketTypeId(),
                row.getReservationId(),
                row.getRow(),
                row.getNumber(),
                row.getSectorName(),
                row.getXCoordinate(),
                row.getYCoordinate()
        );
    }
}
