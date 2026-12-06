package ifmo.poster.event.application.port.in;

import ifmo.poster.event.domain.Tag;
import java.util.List;
import reactor.core.publisher.Mono;

public interface TagUseCase {

    Mono<Tag> create(String name);

    Mono<Tag> getById(Long id);

    Mono<List<Tag>> findAll(int page, int size);

    Mono<Tag> update(Long id, String name);

    Mono<Void> delete(Long id);
}
