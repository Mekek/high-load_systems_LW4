package ifmo.poster.event.domain;

import ifmo.poster.contracts.enums.EventStatus;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Event {

    private Long id;

    @Size(max = 100)
    @NotNull
    private String eventName;

    @Size(max = 200)
    private String description;

    @Size(max = 200)
    @NotNull
    private String location;

    @NotNull
    private LocalDateTime dateTime;

    @NotNull
    private EventStatus status = EventStatus.PENDING;

    @Size (max = 500)
    private String blockReason;
}