package ifmo.poster.event.adapter.in.web;

import ifmo.poster.event.adapter.in.web.SeatResponse;
import ifmo.poster.event.domain.Seat;

public final class SeatMapper {

    private SeatMapper() {
        throw new AssertionError("Suppress default constructor for noninstantiability");
    }

    public static SeatResponse toResponse(Seat seat) {
        boolean available = seat.getTicketId() == null
                && (seat.getReservationId() == null || seat.getReservationId().isBlank());
        return new SeatResponse(
                seat.getId(),
                seat.getEventId(),
                seat.getTicketTypeId(),
                seat.getRow(),
                seat.getNumber(),
                seat.getSectorName(),
                seat.getXCoordinate(),
                seat.getYCoordinate(),
                seat.getReservationId(),
                available
        );
    }
}
