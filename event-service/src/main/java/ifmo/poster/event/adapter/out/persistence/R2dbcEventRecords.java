package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.EventRecords;
import ifmo.poster.event.domain.Event;
import ifmo.poster.event.domain.EventName;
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
        return events.save(toRow(event)).map(R2dbcEventRecords::toDomain);
    }

    @Override
    public Mono<Event> findById(Long id) {
        return events.findById(id).map(R2dbcEventRecords::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return events.deleteById(id);
    }

    @Override
    public Flux<Event> findNextBatchOfEvents(String status, Long lastSeenId, int limit) {
        return events.findNextBatchOfEvents(status, lastSeenId, limit).map(R2dbcEventRecords::toDomain);
    }

    private static ifmo.poster.event.adapter.out.persistence.entity.Event toRow(Event event) {
        var row = new ifmo.poster.event.adapter.out.persistence.entity.Event();
        row.setId(event.getId());
        row.setEventName(event.getEventName().value());
        row.setDescription(event.getDescription());
        row.setLocation(event.getLocation());
        row.setDateTime(event.getDateTime());
        row.setStatus(event.getStatus());
        row.setBlockReason(event.getBlockReason());
        return row;
    }

    private static Event toDomain(ifmo.poster.event.adapter.out.persistence.entity.Event row) {
        return Event.restore(
                row.getId(),
                new EventName(row.getEventName()),
                row.getDescription(),
                row.getLocation(),
                row.getDateTime(),
                row.getStatus(),
                row.getBlockReason()
        );
    }
}
