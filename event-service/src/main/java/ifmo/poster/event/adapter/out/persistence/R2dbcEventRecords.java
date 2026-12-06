package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.EventRecords;
import ifmo.poster.event.domain.Event;
import ifmo.poster.event.adapter.out.persistence.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcEventRecords implements EventRecords {

    private final EventRepository events;

    @Override
    public Mono<Event> save(Event event) {
        var row = PersistenceCopies.copy(event, ifmo.poster.event.adapter.out.persistence.entity.Event::new);
        return PersistenceCopies.map(events.save(row), Event::new);
    }

    @Override
    public Mono<Event> findById(Long id) {
        return PersistenceCopies.map(events.findById(id), Event::new);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return events.deleteById(id);
    }

    @Override
    public Flux<Event> findNextBatchOfEvents(String status, Long lastSeenId, int limit) {
        return PersistenceCopies.map(events.findNextBatchOfEvents(status, lastSeenId, limit), Event::new);
    }
}
