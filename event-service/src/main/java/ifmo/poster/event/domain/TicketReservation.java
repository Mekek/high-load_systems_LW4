package ifmo.poster.event.domain;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor
public class TicketReservation {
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
        this.publicId = publicId;
        this.eventId = eventId;
        this.ticketTypeId = ticketTypeId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = "ACTIVE";
        this.createdAt = LocalDateTime.now();
    }
}
