package ifmo.poster.event.domain;
import ifmo.poster.contracts.enums.WaitlistStatus;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
public class TicketWaitlist {
    private Long id;
    private Long userId;
    private Long eventId;
    private Long ticketTypeId;
    private WaitlistStatus status;
    private LocalDateTime createdAt;
    public TicketWaitlist(Long userId, Long eventId, Long ticketTypeId, WaitlistStatus status) {
        this.userId = userId;
        this.eventId = eventId;
        this.ticketTypeId = ticketTypeId;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }
}