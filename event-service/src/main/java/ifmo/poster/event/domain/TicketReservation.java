package ifmo.poster.event.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.Getter;

@Getter
public class TicketReservation {
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private Long id;
    private String publicId;
    private Long eventId;
    private Long ticketTypeId;
    private int quantity;
    private BigDecimal unitPrice;
    private String status;
    private LocalDateTime createdAt;

    public TicketReservation(
            String publicId,
            Long eventId,
            Long ticketTypeId,
            int quantity,
            BigDecimal unitPrice
    ) {
        if (publicId == null || publicId.isBlank()) {
            throw new IllegalArgumentException("publicId обязателен");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество мест в резерве должно быть положительным");
        }
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("Цена за билет не может быть отрицательной");
        }
        this.id = null;
        this.publicId = publicId;
        this.eventId = Objects.requireNonNull(eventId, "eventId обязателен");
        this.ticketTypeId = Objects.requireNonNull(ticketTypeId, "ticketTypeId обязателен");
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = STATUS_ACTIVE;
        this.createdAt = LocalDateTime.now();
    }

    public static TicketReservation restore(
            Long id,
            String publicId,
            Long eventId,
            Long ticketTypeId,
            int quantity,
            BigDecimal unitPrice,
            String status,
            LocalDateTime createdAt
    ) {
        return new TicketReservation(id, publicId, eventId, ticketTypeId, quantity, unitPrice, status, createdAt);
    }

    private TicketReservation(
            Long id,
            String publicId,
            Long eventId,
            Long ticketTypeId,
            int quantity,
            BigDecimal unitPrice,
            String status,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.publicId = publicId;
        this.eventId = eventId;
        this.ticketTypeId = ticketTypeId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = status;
        this.createdAt = createdAt;
    }

    public boolean isCancelled() {
        return STATUS_CANCELLED.equals(this.status);
    }

    public void cancel() {
        this.status = STATUS_CANCELLED;
    }
}
