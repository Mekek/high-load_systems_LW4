package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.ReservationHoldRecords;
import ifmo.poster.event.application.port.out.ReservationRecords;
import ifmo.poster.event.domain.TicketReservation;
import ifmo.poster.event.domain.TicketReservationHold;
import ifmo.poster.event.adapter.out.persistence.TicketReservationHoldRepository;
import ifmo.poster.event.adapter.out.persistence.TicketReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcReservationRecords implements ReservationRecords, ReservationHoldRecords {

    private final TicketReservationRepository reservations;
    private final TicketReservationHoldRepository holds;

    @Override
    public Mono<TicketReservation> save(TicketReservation reservation) {
        var row = PersistenceCopies.copy(reservation, ifmo.poster.event.adapter.out.persistence.entity.TicketReservation::new);
        return PersistenceCopies.map(reservations.save(row), TicketReservation::new);
    }

    @Override
    public Mono<TicketReservation> findByPublicId(String publicId) {
        return PersistenceCopies.map(reservations.findByPublicId(publicId), TicketReservation::new);
    }

    @Override
    public Mono<TicketReservationHold> save(TicketReservationHold hold) {
        var row = PersistenceCopies.copy(hold, ifmo.poster.event.adapter.out.persistence.entity.TicketReservationHold::new);
        return PersistenceCopies.map(holds.save(row), TicketReservationHold::new);
    }
}
