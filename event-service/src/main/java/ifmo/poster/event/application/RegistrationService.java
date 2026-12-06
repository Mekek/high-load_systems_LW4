package ifmo.poster.event.application;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.enums.RegistrationStatus;
import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.application.port.in.RegistrationUseCase;
import ifmo.poster.event.application.port.out.RegistrationRecords;
import ifmo.poster.event.domain.EventRegistration;
import ifmo.poster.security.AuthenticatedUser;
import java.util.List;
import lombok.RequiredArgsConstructor;
import ifmo.poster.contracts.exception.ForbiddenException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

@Service
@RequiredArgsConstructor
public class RegistrationService implements RegistrationUseCase {

    private final RegistrationRecords registrationRepository;
    private final EventService eventService;
    private final TransactionalOperator transactionalOperator;

    @Override
    public Mono<EventRegistration> create(EventRegistration registration) {
        Mono<EventRegistration> pipeline = eventService.requireEvent(registration.getEventId())
                .flatMap(event -> {
                    if (event.getStatus() != EventStatus.ACTIVE) {
                        return Mono.error(new ConflictException(
                                "Регистрация невозможна, так как событие не активно: eventId="
                                        + registration.getEventId()
                        ));
                    }
                    return Mono.just(event);
                })
                .then(registrationRepository.existsByUserIdAndEventId(
                        registration.getUserId(), registration.getEventId()))
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new ConflictException(
                                "Регистрация уже существует для userId=" + registration.getUserId()
                                        + ", eventId=" + registration.getEventId()
                        ));
                    }
                    return registrationRepository.save(registration);
                });
        return transactionalOperator.transactional(pipeline);
    }

    @Override
    public Mono<EventRegistration> getById(Long id) {
        return requireRegistration(id);
    }

    @Override
    public Mono<Tuple2<List<EventRegistration>, Long>> findAll(
            Long eventId,
            Long userId,
            int page,
            int size,
            AuthenticatedUser actor
    ) {
        Long effectiveUserId = actor.isAdmin() ? userId : actor.id();
        long offset = Pagination.offset(page, size);
        Mono<List<EventRegistration>> items = registrationRepository
                .findFilteredPaged(eventId, effectiveUserId, size, offset)
                .collectList();
        Mono<Long> total = registrationRepository.countFiltered(eventId, effectiveUserId);
        return Mono.zip(items, total);
    }

    @Override
    public Mono<EventRegistration> update(Long id, RegistrationStatus status, AuthenticatedUser actor) {
        return requireRegistration(id)
                .flatMap(registration -> {
                    if (!actor.isAdmin() && !actor.owns(registration.getUserId())) {
                        return Mono.error(new ForbiddenException("Нельзя управлять чужой регистрацией"));
                    }
                    registration.setStatus(status);
                    return registrationRepository.save(registration);
                });
    }

    @Override
    public Mono<Void> delete(Long id, AuthenticatedUser actor) {
        return requireRegistration(id)
                .flatMap(registration -> {
                    if (!actor.isAdmin() && !actor.owns(registration.getUserId())) {
                        return Mono.error(new ForbiddenException("Нельзя управлять чужой регистрацией"));
                    }
                    return registrationRepository.deleteById(id);
                });
    }

    private Mono<EventRegistration> requireRegistration(Long id) {
        return registrationRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Регистрация не найдена: id=" + id)));
    }
}
