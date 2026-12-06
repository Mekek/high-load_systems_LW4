package ifmo.poster.event.application;

import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.application.port.in.TagUseCase;
import ifmo.poster.event.application.port.out.TagRecords;
import ifmo.poster.event.domain.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class TagService implements TagUseCase {

    private final TagRecords tagRepository;

    @Override
    public Mono<Tag> create(String name) {
        String normalized = name.trim();
        return tagRepository.existsByNameIgnoreCase(normalized)
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new ConflictException("Тег уже существует: " + name));
                    }
                    Tag tag = new Tag();
                    tag.setName(normalized);
                    return tagRepository.save(tag);
                });
    }

    @Override
    public Mono<Tag> getById(Long id) {
        return requireTag(id);
    }

    @Override
    public Mono<List<Tag>> findAll(int page, int size) {
        long offset = Pagination.offset(page, size);
        return tagRepository.findAllPaged(size, offset).collectList();
    }

    @Override
    public Mono<Tag> update(Long id, String name) {
        String normalized = name.trim();
        return requireTag(id)
                .flatMap(tag -> tagRepository.findByNameIgnoreCase(normalized)
                        .flatMap(existing -> {
                            if (!existing.getId().equals(id)) {
                                return Mono.<Tag>error(new ConflictException("Тег уже существует: " + name));
                            }
                            return Mono.just(tag);
                        })
                        .switchIfEmpty(Mono.just(tag)))
                .flatMap(tag -> {
                    tag.setName(normalized);
                    return tagRepository.save(tag);
                });
    }

    @Override
    public Mono<Void> delete(Long id) {
        return requireTag(id).flatMap(tag -> tagRepository.deleteById(id));
    }

    Mono<Tag> requireTag(Long id) {
        return tagRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Тег не найден: id=" + id)));
    }

    Mono<Tag> findOrCreateByName(String name) {
        String normalized = name.trim();
        return tagRepository.findByNameIgnoreCase(normalized)
                .switchIfEmpty(Mono.defer(() -> {
                    Tag tag = new Tag();
                    tag.setName(normalized);
                    return tagRepository.save(tag);
                }));
    }
}
