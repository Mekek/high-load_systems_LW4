package ifmo.poster.event.domain;

import java.util.Objects;
import lombok.Getter;

@Getter
public class TicketReservationHold {
    private Long id;
    private Long reservationId;

    public TicketReservationHold(Long reservationId) {
        this.id = null;
        this.reservationId = Objects.requireNonNull(reservationId, "reservationId обязателен");
    }

    public static TicketReservationHold restore(Long id, Long reservationId) {
        return new TicketReservationHold(id, reservationId);
    }

    private TicketReservationHold(Long id, Long reservationId) {
        this.id = id;
        this.reservationId = reservationId;
    }
}
