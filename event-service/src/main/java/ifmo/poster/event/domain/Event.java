package ifmo.poster.event.domain;
import ifmo.poster.contracts.enums.EventStatus;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class Event {
    private Long id;
    private String eventName;
    private String description;
    private String location;
    private LocalDateTime dateTime;
    private EventStatus status = EventStatus.PENDING;
    private String blockReason;
}