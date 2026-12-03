package ifmo.poster.event.domain;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Seat {

    private Long id;

    private Long ticketId;

    private Long eventId;

    private Long ticketTypeId;

    private String reservationId;

    @Size(max = 10)
    private String row;

    @NotNull 
    private int number;

    @Size(max = 50)
    private String sectorName;

    private Double xCoordinate;

    private Double yCoordinate;
}
