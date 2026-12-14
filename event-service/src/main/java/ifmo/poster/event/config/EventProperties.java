package ifmo.poster.event.config;

import ifmo.poster.event.application.port.out.EventSettings;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "event")
public record EventProperties(
        Inventory inventory,
        Reservation reservation
) implements EventSettings {
    @Override
    public int defaultSeatsPerTicketType() {
        return inventory.defaultSeatsPerTicketType();
    }

    @Override
    public int minReservationQuantity() {
        return reservation.minQuantity();
    }

    @Override
    public int maxReservationQuantity() {
        return reservation.maxQuantity();
    }

    public record Inventory(int defaultSeatsPerTicketType) {
    }

    public record Reservation(int minQuantity, int maxQuantity) {
    }
}
