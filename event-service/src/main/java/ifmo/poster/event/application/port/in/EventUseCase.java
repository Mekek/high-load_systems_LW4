package ifmo.poster.event.application.port.in;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.event.application.EventDetails;
import ifmo.poster.event.application.NewEvent;
import ifmo.poster.event.domain.Event;
import ifmo.poster.security.AuthenticatedUser;
import java.util.List;
import reactor.core.publisher.Mono;

public interface EventUseCase {

    Mono<EventDetails> create(NewEvent command);

    Mono<List<EventDetails>> createBulk(List<NewEvent> events);

    Mono<Void> clearAllData();

    Mono<EventDetails> getById(Long id, AuthenticatedUser actor);

    Mono<Event> getBriefById(Long id);

    Mono<List<EventDetails>> findNextBatch(Long afterId, int limit, EventStatus status, AuthenticatedUser actor);

    Mono<EventDetails> update(Long id, Event draft, List<String> tagNames);

    Mono<EventDetails> moderate(Long id, EventStatus status, String blockReason);

    Mono<Void> delete(Long id);
}
