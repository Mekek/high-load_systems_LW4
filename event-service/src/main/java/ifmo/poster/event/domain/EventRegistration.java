package ifmo.poster.event.domain;
import java.time.LocalDateTime;
import ifmo.poster.contracts.enums.RegistrationStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Getter
@Setter
@NoArgsConstructor 
public class EventRegistration {
    private Long id;
    private Long userId;
    private Long eventId;
    private LocalDateTime registrationDate;
    private RegistrationStatus status;
    public EventRegistration(Long userId, Long eventId, RegistrationStatus status) {
        this.userId = userId;
        this.eventId = eventId;
        this.registrationDate = LocalDateTime.now();
        this.status = status;
    }
}