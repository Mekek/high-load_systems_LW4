package ifmo.poster.event.application.port.out;

import ifmo.poster.event.domain.EventTag;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface EventTagRecords {

    Mono<EventTag> save(EventTag eventTag);

    Mono<Void> deleteByEventId(Long eventId);

    Flux<Long> findTagIdsByEventId(Long eventId);
}
