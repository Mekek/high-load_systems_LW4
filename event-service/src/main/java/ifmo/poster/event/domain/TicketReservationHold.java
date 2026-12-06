package ifmo.poster.event.domain;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
public class TicketReservationHold {
    private Long id;
    private Long reservationId;
    public TicketReservationHold(Long reservationId) {
        this.reservationId = reservationId;
    }
}
