package ifmo.poster.event.application.port.in;

import ifmo.poster.contracts.enums.RegistrationStatus;
import ifmo.poster.event.domain.EventRegistration;
import ifmo.poster.security.AuthenticatedUser;
import java.util.List;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

public interface RegistrationUseCase {

    Mono<EventRegistration> create(EventRegistration registration);

    Mono<EventRegistration> getById(Long id);

    Mono<Tuple2<List<EventRegistration>, Long>> findAll(
            Long eventId, Long userId, int page, int size, AuthenticatedUser actor);

    Mono<EventRegistration> update(Long id, RegistrationStatus status, AuthenticatedUser actor);

    Mono<Void> delete(Long id, AuthenticatedUser actor);
}
