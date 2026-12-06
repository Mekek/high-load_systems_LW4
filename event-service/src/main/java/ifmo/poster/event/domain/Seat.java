package ifmo.poster.event.domain;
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
    private String row;
    private int number;
    private String sectorName;
    private Double xCoordinate;
    private Double yCoordinate;
}
