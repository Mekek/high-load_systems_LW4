package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.RegistrationRecords;
import ifmo.poster.event.domain.EventRegistration;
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
        return registrations.save(toRow(registration)).map(R2dbcRegistrationRecords::toDomain);
    }

    @Override
    public Mono<EventRegistration> findById(Long id) {
        return registrations.findById(id).map(R2dbcRegistrationRecords::toDomain);
    }

    @Override
    public Mono<Boolean> existsByUserIdAndEventId(Long userId, Long eventId) {
        return registrations.existsByUserIdAndEventId(userId, eventId);
    }

    @Override
    public Flux<EventRegistration> findFilteredPaged(Long eventId, Long userId, int limit, long offset) {
        return registrations.findFilteredPaged(eventId, userId, limit, offset)
                .map(R2dbcRegistrationRecords::toDomain);
    }

    @Override
    public Mono<Long> countFiltered(Long eventId, Long userId) {
        return registrations.countFiltered(eventId, userId);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return registrations.deleteById(id);
    }

    private static ifmo.poster.event.adapter.out.persistence.entity.EventRegistration toRow(EventRegistration registration) {
        var row = new ifmo.poster.event.adapter.out.persistence.entity.EventRegistration();
        row.setId(registration.getId());
        row.setUserId(registration.getUserId());
        row.setEventId(registration.getEventId());
        row.setRegistrationDate(registration.getRegistrationDate());
        row.setStatus(registration.getStatus());
        return row;
    }

    private static EventRegistration toDomain(ifmo.poster.event.adapter.out.persistence.entity.EventRegistration row) {
        return EventRegistration.restore(
                row.getId(),
                row.getUserId(),
                row.getEventId(),
                row.getRegistrationDate(),
                row.getStatus()
        );
    }
}
