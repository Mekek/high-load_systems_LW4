package ifmo.poster.event.application.port.out;

import ifmo.poster.event.domain.Tag;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TagRecords {

    Mono<Tag> save(Tag tag);

    Mono<Tag> findById(Long id);

    Mono<Tag> findByNameIgnoreCase(String name);

    Mono<Boolean> existsByNameIgnoreCase(String name);

    Flux<Tag> findAllPaged(int limit, long offset);

    Mono<Void> deleteById(Long id);
}
