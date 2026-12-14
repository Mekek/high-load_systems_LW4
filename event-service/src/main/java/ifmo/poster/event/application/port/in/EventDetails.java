package ifmo.poster.event.application.port.in;

import ifmo.poster.event.domain.Event;
import ifmo.poster.event.domain.Tag;
import java.util.List;

public record EventDetails(Event event, List<Tag> tags) {
}
