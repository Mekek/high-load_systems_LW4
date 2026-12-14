package ifmo.poster.event.adapter.in.web;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.event.EventBriefDto;
import ifmo.poster.event.adapter.in.web.CreateEventRequest;
import ifmo.poster.event.adapter.in.web.EventResponse;
import ifmo.poster.event.adapter.in.web.TagResponse;
import ifmo.poster.event.adapter.in.web.UpdateEventRequest;
import ifmo.poster.event.application.port.in.EventDetails;
import ifmo.poster.event.application.port.in.NewEvent;
import ifmo.poster.event.domain.Event;
import java.util.List;

public final class EventMapper {

    private EventMapper() {
        throw new AssertionError("Suppress default constructor for noninstantiability");
    }

    public static NewEvent toNewEvent(CreateEventRequest request) {
        return new NewEvent(toEntity(request), request.tagNames());
    }

    public static Event toEntity(CreateEventRequest request) {
        Event event = new Event();
        event.setEventName(request.eventName().trim());
        event.setDescription(request.description().trim());
        event.setLocation(request.location().trim());
        event.setDateTime(request.dateTime());
        event.setStatus(request.status() == null ? EventStatus.PENDING : request.status());
        event.setBlockReason(blankToNull(request.blockReason()));
        return event;
    }

    public static void updateEntity(Event event, UpdateEventRequest request) {
        event.setEventName(request.eventName().trim());
        event.setDescription(request.description().trim());
        event.setLocation(request.location().trim());
        event.setDateTime(request.dateTime());
        event.setStatus(request.status());
        event.setBlockReason(blankToNull(request.blockReason()));
    }

    public static EventResponse toResponse(EventDetails details) {
        List<TagResponse> tags = details.tags().stream().map(TagMapper::toResponse).toList();
        return toResponse(details.event(), tags);
    }

    public static EventResponse toResponse(Event event, List<TagResponse> tags) {
        return new EventResponse(
                event.getId(),
                event.getEventName(),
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
                event.getEventName(),
                event.getLocation(),
                event.getDateTime(),
                event.getStatus()
        );
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
