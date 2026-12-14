package ifmo.poster.event.domain;

import ifmo.poster.contracts.enums.RegistrationStatus;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.Getter;

@Getter
public class EventRegistration {
    private Long id;
    private Long userId;
    private Long eventId;
    private LocalDateTime registrationDate;
    private RegistrationStatus status;

    public EventRegistration(Long userId, Long eventId, RegistrationStatus status) {
        this.id = null;
        this.userId = Objects.requireNonNull(userId, "userId обязателен");
        this.eventId = Objects.requireNonNull(eventId, "eventId обязателен");
        this.registrationDate = LocalDateTime.now();
        this.status = Objects.requireNonNull(status, "Статус регистрации обязателен");
    }

    public static EventRegistration restore(
            Long id,
            Long userId,
            Long eventId,
            LocalDateTime registrationDate,
            RegistrationStatus status
    ) {
        return new EventRegistration(id, userId, eventId, registrationDate, status);
    }

    private EventRegistration(
            Long id,
            Long userId,
            Long eventId,
            LocalDateTime registrationDate,
            RegistrationStatus status
    ) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    public void changeStatus(RegistrationStatus newStatus) {
        this.status = Objects.requireNonNull(newStatus, "Статус регистрации обязателен");
    }
}
