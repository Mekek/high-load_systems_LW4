package ifmo.poster.event.domain;

import ifmo.poster.contracts.exception.ConflictException;
import java.util.Objects;
import lombok.Getter;

@Getter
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

    public static Seat createDefault(
            Long eventId,
            Long ticketTypeId,
            String row,
            int number,
            String sectorName
    ) {
        Objects.requireNonNull(eventId, "eventId обязателен");
        Objects.requireNonNull(ticketTypeId, "ticketTypeId обязателен");
        if (row == null || row.isBlank()) {
            throw new IllegalArgumentException("Ряд обязателен");
        }
        if (number <= 0) {
            throw new IllegalArgumentException("Номер места должен быть положительным");
        }
        return new Seat(null, null, eventId, ticketTypeId, null, row.trim(), number, sectorName, null, null);
    }

    public static Seat restore(
            Long id,
            Long ticketId,
            Long eventId,
            Long ticketTypeId,
            String reservationId,
            String row,
            int number,
            String sectorName,
            Double xCoordinate,
            Double yCoordinate
    ) {
        return new Seat(id, ticketId, eventId, ticketTypeId, reservationId, row, number, sectorName, xCoordinate, yCoordinate);
    }

    private Seat(
            Long id,
            Long ticketId,
            Long eventId,
            Long ticketTypeId,
            String reservationId,
            String row,
            int number,
            String sectorName,
            Double xCoordinate,
            Double yCoordinate
    ) {
        this.id = id;
        this.ticketId = ticketId;
        this.eventId = eventId;
        this.ticketTypeId = ticketTypeId;
        this.reservationId = reservationId;
        this.row = row;
        this.number = number;
        this.sectorName = sectorName;
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;
    }

    public boolean isAvailable() {
        return ticketId == null && (reservationId == null || reservationId.isBlank());
    }

    public void reserve(String reservationId) {
        if (reservationId == null || reservationId.isBlank()) {
            throw new IllegalArgumentException("reservationId не может быть пустым");
        }
        if (!isAvailable()) {
            throw new ConflictException("Место уже занято или зарезервировано: id=" + id);
        }
        this.reservationId = reservationId;
    }

    public void release() {
        this.reservationId = null;
    }
}
