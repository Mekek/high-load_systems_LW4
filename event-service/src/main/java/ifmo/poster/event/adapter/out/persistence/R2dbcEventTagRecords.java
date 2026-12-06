package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.EventTagRecords;
import ifmo.poster.event.domain.EventTag;
import ifmo.poster.event.adapter.out.persistence.EventTagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcEventTagRecords implements EventTagRecords {

    private final EventTagRepository eventTags;

    @Override
    public Mono<EventTag> save(EventTag eventTag) {
        var row = PersistenceCopies.copy(eventTag, ifmo.poster.event.adapter.out.persistence.entity.EventTag::new);
        return PersistenceCopies.map(eventTags.save(row), EventTag::new);
    }

    @Override
    public Mono<Void> deleteByEventId(Long eventId) {
        return eventTags.deleteByEventId(eventId);
    }

    @Override
    public Flux<Long> findTagIdsByEventId(Long eventId) {
        return eventTags.findTagIdsByEventId(eventId);
    }
}
