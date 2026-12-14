package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.EventTagRecords;
import ifmo.poster.event.domain.EventTag;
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
        return eventTags.save(toRow(eventTag)).map(R2dbcEventTagRecords::toDomain);
    }

    @Override
    public Mono<Void> deleteByEventId(Long eventId) {
        return eventTags.deleteByEventId(eventId);
    }

    @Override
    public Flux<Long> findTagIdsByEventId(Long eventId) {
        return eventTags.findTagIdsByEventId(eventId);
    }

    private static ifmo.poster.event.adapter.out.persistence.entity.EventTag toRow(EventTag eventTag) {
        var row = new ifmo.poster.event.adapter.out.persistence.entity.EventTag();
        row.setId(eventTag.getId());
        row.setEventId(eventTag.getEventId());
        row.setTagId(eventTag.getTagId());
        return row;
    }

    private static EventTag toDomain(ifmo.poster.event.adapter.out.persistence.entity.EventTag row) {
        return EventTag.restore(row.getId(), row.getEventId(), row.getTagId());
    }
}
