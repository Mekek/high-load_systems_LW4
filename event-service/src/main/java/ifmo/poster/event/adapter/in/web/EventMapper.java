package ifmo.poster.event.adapter.in.web;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.event.EventBriefDto;
import ifmo.poster.event.application.port.in.EventDetails;
import ifmo.poster.event.application.port.in.NewEvent;
import ifmo.poster.event.domain.Event;
import ifmo.poster.event.domain.EventName;
import java.util.List;

public final class EventMapper {

    private EventMapper() {
        throw new AssertionError("Suppress default constructor for noninstantiability");
    }

    public static NewEvent toNewEvent(CreateEventRequest request) {
        return new NewEvent(toEntity(request), request.tagNames());
    }

    public static Event toEntity(CreateEventRequest request) {
        return new Event(
                new EventName(request.eventName()),
                request.description(),
                request.location(),
                request.dateTime(),
                request.status() == null ? EventStatus.PENDING : request.status(),
                request.blockReason()
        );
    }

    public static Event toDraft(UpdateEventRequest request) {
        return Event.restore(
                null,
                new EventName(request.eventName()),
                request.description(),
                request.location(),
                request.dateTime(),
                request.status(),
                request.blockReason()
        );
    }

    public static EventResponse toResponse(EventDetails details) {
        List<TagResponse> tags = details.tags().stream().map(TagMapper::toResponse).toList();
        return toResponse(details.event(), tags);
    }

    public static EventResponse toResponse(Event event, List<TagResponse> tags) {
        return new EventResponse(
                event.getId(),
                event.getEventName().value(),
                event.getDescription(),
                event.getLocation(),
                event.getDateTime(),
                event.getStatus(),
                event.getBlockReason(),
                tags
        );
    }

    public static EventBriefDto toBrief(Event event) {
        return new EventBriefDto(
                event.getId(),
                event.getEventName().value(),
                event.getLocation(),
                event.getDateTime(),
                event.getStatus()
        );
    }
}
