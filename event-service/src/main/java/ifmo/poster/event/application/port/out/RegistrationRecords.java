package ifmo.poster.event.application.port.out;

import ifmo.poster.event.domain.EventRegistration;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RegistrationRecords {

    Mono<EventRegistration> save(EventRegistration registration);

    Mono<EventRegistration> findById(Long id);

    Mono<Boolean> existsByUserIdAndEventId(Long userId, Long eventId);

    Flux<EventRegistration> findFilteredPaged(Long eventId, Long userId, int limit, long offset);

    Mono<Long> countFiltered(Long eventId, Long userId);

    Mono<Void> deleteById(Long id);
}
