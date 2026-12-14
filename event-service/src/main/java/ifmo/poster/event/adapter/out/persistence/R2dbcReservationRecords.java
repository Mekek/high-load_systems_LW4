package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.ReservationHoldRecords;
import ifmo.poster.event.application.port.out.ReservationRecords;
import ifmo.poster.event.domain.TicketReservation;
import ifmo.poster.event.domain.TicketReservationHold;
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
        return reservations.save(toRow(reservation)).map(R2dbcReservationRecords::toDomain);
    }

    @Override
    public Mono<TicketReservation> findByPublicId(String publicId) {
        return reservations.findByPublicId(publicId).map(R2dbcReservationRecords::toDomain);
    }

    @Override
    public Mono<TicketReservationHold> save(TicketReservationHold hold) {
        return holds.save(toRow(hold)).map(R2dbcReservationRecords::toDomain);
    }

    private static ifmo.poster.event.adapter.out.persistence.entity.TicketReservation toRow(TicketReservation reservation) {
        var row = new ifmo.poster.event.adapter.out.persistence.entity.TicketReservation();
        row.setId(reservation.getId());
        row.setPublicId(reservation.getPublicId());
        row.setEventId(reservation.getEventId());
        row.setTicketTypeId(reservation.getTicketTypeId());
        row.setQuantity(reservation.getQuantity());
        row.setUnitPrice(reservation.getUnitPrice());
        row.setStatus(reservation.getStatus());
        row.setCreatedAt(reservation.getCreatedAt());
        return row;
    }

    private static TicketReservation toDomain(ifmo.poster.event.adapter.out.persistence.entity.TicketReservation row) {
        return TicketReservation.restore(
                row.getId(),
                row.getPublicId(),
                row.getEventId(),
                row.getTicketTypeId(),
                row.getQuantity(),
                row.getUnitPrice(),
                row.getStatus(),
                row.getCreatedAt()
        );
    }

    private static ifmo.poster.event.adapter.out.persistence.entity.TicketReservationHold toRow(TicketReservationHold hold) {
        var row = new ifmo.poster.event.adapter.out.persistence.entity.TicketReservationHold();
        row.setId(hold.getId());
        row.setReservationId(hold.getReservationId());
        return row;
    }

    private static TicketReservationHold toDomain(ifmo.poster.event.adapter.out.persistence.entity.TicketReservationHold row) {
        return TicketReservationHold.restore(row.getId(), row.getReservationId());
    }
}
