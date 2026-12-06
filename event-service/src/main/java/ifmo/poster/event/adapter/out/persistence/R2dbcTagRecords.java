package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.TagRecords;
import ifmo.poster.event.domain.Tag;
import ifmo.poster.event.adapter.out.persistence.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcTagRecords implements TagRecords {

    private final TagRepository tags;

    @Override
    public Mono<Tag> save(Tag tag) {
        var row = PersistenceCopies.copy(tag, ifmo.poster.event.adapter.out.persistence.entity.Tag::new);
        return PersistenceCopies.map(tags.save(row), Tag::new);
    }

    @Override
    public Mono<Tag> findById(Long id) {
        return PersistenceCopies.map(tags.findById(id), Tag::new);
    }

    @Override
    public Mono<Tag> findByNameIgnoreCase(String name) {
        return PersistenceCopies.map(tags.findByNameIgnoreCase(name), Tag::new);
    }

    @Override
    public Mono<Boolean> existsByNameIgnoreCase(String name) {
        return tags.existsByNameIgnoreCase(name);
    }

    @Override
    public Flux<Tag> findAllPaged(int limit, long offset) {
        return PersistenceCopies.map(tags.findAllPaged(limit, offset), Tag::new);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return tags.deleteById(id);
    }
}
