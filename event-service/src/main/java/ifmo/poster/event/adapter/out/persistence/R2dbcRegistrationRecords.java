package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.RegistrationRecords;
import ifmo.poster.event.domain.EventRegistration;
import ifmo.poster.event.adapter.out.persistence.EventRegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcRegistrationRecords implements RegistrationRecords {

    private final EventRegistrationRepository registrations;

    @Override
    public Mono<EventRegistration> save(EventRegistration registration) {
        var row = PersistenceCopies.copy(registration, ifmo.poster.event.adapter.out.persistence.entity.EventRegistration::new);
        return PersistenceCopies.map(registrations.save(row), EventRegistration::new);
    }

    @Override
    public Mono<EventRegistration> findById(Long id) {
        return PersistenceCopies.map(registrations.findById(id), EventRegistration::new);
    }

    @Override
    public Mono<Boolean> existsByUserIdAndEventId(Long userId, Long eventId) {
        return registrations.existsByUserIdAndEventId(userId, eventId);
    }

    @Override
    public Flux<EventRegistration> findFilteredPaged(Long eventId, Long userId, int limit, long offset) {
        return PersistenceCopies.map(
                registrations.findFilteredPaged(eventId, userId, limit, offset),
                EventRegistration::new
        );
    }

    @Override
    public Mono<Long> countFiltered(Long eventId, Long userId) {
        return registrations.countFiltered(eventId, userId);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return registrations.deleteById(id);
    }
}
