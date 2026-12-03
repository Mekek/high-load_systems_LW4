package ifmo.poster.event.domain;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.*;

@Getter
@Setter
public class Tag {

    private Long id;

    @Size(max = 100)
    @NotNull 
    private String name;
}