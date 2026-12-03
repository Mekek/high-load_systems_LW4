package ifmo.poster.event.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.*;

@Getter
@Setter
@NoArgsConstructor
public class TicketReservation {

    private Long id;

    @Size (max = 36)
    @NotNull 
    private String publicId;

    @NotNull 
    private Long eventId;

    @NotNull 
    private Long ticketTypeId;

    @NotNull
    private int quantity;

    @NotNull 
    private BigDecimal unitPrice;

    @NotNull 
    @Size (max = 20)
    private String status;

    @NotNull 
    private LocalDateTime createdAt;

    public TicketReservation(
            String publicId,
            Long eventId,
            Long ticketTypeId,
            int quantity,
            BigDecimal unitPrice
    ) {
        this.publicId = publicId;
        this.eventId = eventId;
        this.ticketTypeId = ticketTypeId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }
}
