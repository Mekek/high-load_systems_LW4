package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.TagRecords;
import ifmo.poster.event.domain.Tag;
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
        return tags.save(toRow(tag)).map(R2dbcTagRecords::toDomain);
    }

    @Override
    public Mono<Tag> findById(Long id) {
        return tags.findById(id).map(R2dbcTagRecords::toDomain);
    }

    @Override
    public Mono<Tag> findByNameIgnoreCase(String name) {
        return tags.findByNameIgnoreCase(name).map(R2dbcTagRecords::toDomain);
    }

    @Override
    public Mono<Boolean> existsByNameIgnoreCase(String name) {
        return tags.existsByNameIgnoreCase(name);
    }

    @Override
    public Flux<Tag> findAllPaged(int limit, long offset) {
        return tags.findAllPaged(limit, offset).map(R2dbcTagRecords::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return tags.deleteById(id);
    }

    private static ifmo.poster.event.adapter.out.persistence.entity.Tag toRow(Tag tag) {
        var row = new ifmo.poster.event.adapter.out.persistence.entity.Tag();
        row.setId(tag.getId());
        row.setName(tag.getName());
        return row;
    }

    private static Tag toDomain(ifmo.poster.event.adapter.out.persistence.entity.Tag row) {
        return Tag.restore(row.getId(), row.getName());
    }
}
