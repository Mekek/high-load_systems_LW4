package ifmo.poster.event.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.*;

@Getter
@Setter
@NoArgsConstructor
public class TicketReservationHold {

    private Long id;

    @NotNull 
    private Long reservationId;

    public TicketReservationHold(Long reservationId) {
        this.reservationId = reservationId;
    }
}
