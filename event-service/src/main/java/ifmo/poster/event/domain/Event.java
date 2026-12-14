package ifmo.poster.event.domain;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.exception.ConflictException;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.Getter;

@Getter
public class Event {
    private Long id;
    private EventName eventName;
    private String description;
    private String location;
    private LocalDateTime dateTime;
    private EventStatus status;
    private String blockReason;

    public Event(
            EventName eventName,
            String description,
            String location,
            LocalDateTime dateTime,
            EventStatus status,
            String blockReason
    ) {
        if (dateTime == null || dateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Дата события должна быть в будущем");
        }
        String normalizedLocation = requireNonBlank(location, "Локация обязательна");
        EventStatus resolvedStatus = status == null ? EventStatus.PENDING : status;
        String normalizedReason = blankToNull(blockReason);
        if (resolvedStatus == EventStatus.BLOCKED && normalizedReason == null) {
            throw new IllegalArgumentException("Нельзя заблокировать событие без указания причины");
        }
        this.id = null;
        this.eventName = Objects.requireNonNull(eventName, "Название обязательно");
        this.description = description == null ? "" : description.trim();
        this.location = normalizedLocation;
        this.dateTime = dateTime;
        this.status = resolvedStatus;
        this.blockReason = resolvedStatus == EventStatus.BLOCKED ? normalizedReason : null;
    }

    public static Event restore(
            Long id,
            EventName eventName,
            String description,
            String location,
            LocalDateTime dateTime,
            EventStatus status,
            String blockReason
    ) {
        return new Event(id, eventName, description, location, dateTime, status, blockReason);
    }

    private Event(
            Long id,
            EventName eventName,
            String description,
            String location,
            LocalDateTime dateTime,
            EventStatus status,
            String blockReason
    ) {
        this.id = id;
        this.eventName = eventName;
        this.description = description;
        this.location = location;
        this.dateTime = dateTime;
        this.status = status;
        this.blockReason = blockReason;
    }

    public void updateDetails(
            EventName eventName,
            String description,
            String location,
            LocalDateTime dateTime,
            EventStatus status,
            String blockReason
    ) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Дата события обязательна");
        }
        String normalizedLocation = requireNonBlank(location, "Локация обязательна");
        EventStatus resolvedStatus = Objects.requireNonNull(status, "Статус обязателен");
        String normalizedReason = blankToNull(blockReason);
        if (resolvedStatus == EventStatus.BLOCKED && normalizedReason == null) {
            throw new IllegalArgumentException("Для блокировки требуется причина");
        }
        this.eventName = Objects.requireNonNull(eventName, "Название обязательно");
        this.description = description == null ? "" : description.trim();
        this.location = normalizedLocation;
        this.dateTime = dateTime;
        this.status = resolvedStatus;
        this.blockReason = resolvedStatus == EventStatus.BLOCKED ? normalizedReason : null;
    }

    public void approve() {
        if (this.status == EventStatus.ACTIVE) {
            return;
        }
        this.status = EventStatus.ACTIVE;
        this.blockReason = null;
    }

    public void block(String reason) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Для блокировки требуется причина");
        }
        this.status = EventStatus.BLOCKED;
        this.blockReason = reason.trim();
    }

    public void moderate(EventStatus targetStatus, String reason) {
        if (targetStatus == EventStatus.ACTIVE) {
            approve();
            return;
        }
        if (targetStatus == EventStatus.BLOCKED) {
            block(reason);
            return;
        }
        throw new ConflictException("Цензор может установить только ACTIVE или BLOCKED");
    }

    public boolean isActive() {
        return this.status == EventStatus.ACTIVE;
    }

    public boolean isVisibleTo(boolean canViewAllEvents) {
        return canViewAllEvents || isActive();
    }

    private static String requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
