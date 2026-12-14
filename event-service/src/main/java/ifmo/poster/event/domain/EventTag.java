package ifmo.poster.event.domain;

import java.util.Objects;
import lombok.Getter;

@Getter
public class EventTag {
    private Long id;
    private Long eventId;
    private Long tagId;

    public EventTag(Long eventId, Long tagId) {
        this.id = null;
        this.eventId = Objects.requireNonNull(eventId, "eventId обязателен");
        this.tagId = Objects.requireNonNull(tagId, "tagId обязателен");
    }

    public static EventTag restore(Long id, Long eventId, Long tagId) {
        return new EventTag(id, eventId, tagId);
    }

    private EventTag(Long id, Long eventId, Long tagId) {
        this.id = id;
        this.eventId = eventId;
        this.tagId = tagId;
    }
}
