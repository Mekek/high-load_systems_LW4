package ifmo.poster.event.domain;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class TicketType {
    private Long id;
    private String typeName;
    private BigDecimal price;
}