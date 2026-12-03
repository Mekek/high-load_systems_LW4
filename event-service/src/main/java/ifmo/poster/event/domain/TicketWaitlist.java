package ifmo.poster.event.domain;

import ifmo.poster.contracts.enums.WaitlistStatus;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.*;

@Getter
@Setter
@NoArgsConstructor
public class TicketWaitlist {

    private Long id;

    @NotNull 
    private Long userId;

    @NotNull 
    private Long eventId;

    @NotNull 
    private Long ticketTypeId;

    @NotNull
    private WaitlistStatus status;

    @NotNull 
    private LocalDateTime createdAt;

    public TicketWaitlist(Long userId, Long eventId, Long ticketTypeId, WaitlistStatus status) {
        this.userId = userId;
        this.eventId = eventId;
        this.ticketTypeId = ticketTypeId;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }
}