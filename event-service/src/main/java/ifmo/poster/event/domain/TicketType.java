package ifmo.poster.event.domain;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketType {

    private Long id;

    @NotNull 
    @Size (max = 50)
    private String typeName;

    @NotNull 
    private BigDecimal price;
}