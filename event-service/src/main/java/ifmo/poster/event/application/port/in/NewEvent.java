package ifmo.poster.event.application.port.in;

import ifmo.poster.event.domain.Event;
import java.util.List;

public record NewEvent(Event event, List<String> tagNames) {
}
