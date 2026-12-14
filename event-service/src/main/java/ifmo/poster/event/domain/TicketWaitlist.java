package ifmo.poster.event.domain;

import ifmo.poster.contracts.enums.WaitlistStatus;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.Getter;

@Getter
public class TicketWaitlist {
    private Long id;
    private Long userId;
    private Long eventId;
    private Long ticketTypeId;
    private WaitlistStatus status;
    private LocalDateTime createdAt;

    public TicketWaitlist(Long userId, Long eventId, Long ticketTypeId, WaitlistStatus status) {
        this.id = null;
        this.userId = Objects.requireNonNull(userId, "userId обязателен");
        this.eventId = Objects.requireNonNull(eventId, "eventId обязателен");
        this.ticketTypeId = Objects.requireNonNull(ticketTypeId, "ticketTypeId обязателен");
        this.status = Objects.requireNonNull(status, "Статус waitlist обязателен");
        this.createdAt = LocalDateTime.now();
    }

    public static TicketWaitlist restore(
            Long id,
            Long userId,
            Long eventId,
            Long ticketTypeId,
            WaitlistStatus status,
            LocalDateTime createdAt
    ) {
        return new TicketWaitlist(id, userId, eventId, ticketTypeId, status, createdAt);
    }

    private TicketWaitlist(
            Long id,
            Long userId,
            Long eventId,
            Long ticketTypeId,
            WaitlistStatus status,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.ticketTypeId = ticketTypeId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public void changeStatus(WaitlistStatus newStatus) {
        this.status = Objects.requireNonNull(newStatus, "Статус waitlist обязателен");
    }
}
