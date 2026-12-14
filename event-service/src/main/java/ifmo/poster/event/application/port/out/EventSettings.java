package ifmo.poster.event.application.port.out;

public interface EventSettings {
    int defaultSeatsPerTicketType();

    int minReservationQuantity();

    int maxReservationQuantity();
}
