package ifmo.poster.event.application.port.out;

import ifmo.poster.event.domain.Event;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface EventRecords {

    Mono<Event> save(Event event);

    Mono<Event> findById(Long id);

    Mono<Void> deleteById(Long id);

    Flux<Event> findNextBatchOfEvents(String status, Long lastSeenId, int limit);
}
