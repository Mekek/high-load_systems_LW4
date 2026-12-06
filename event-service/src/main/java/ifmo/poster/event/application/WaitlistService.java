package ifmo.poster.event.application;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.enums.WaitlistStatus;
import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.application.port.in.WaitlistUseCase;
import ifmo.poster.event.application.port.out.WaitlistRecords;
import ifmo.poster.event.domain.TicketWaitlist;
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
public class WaitlistService implements WaitlistUseCase {

    private final WaitlistRecords waitlistRepository;
    private final EventService eventService;
    private final TicketTypeService ticketTypeService;
    private final TransactionalOperator transactionalOperator;

    @Override
    public Mono<TicketWaitlist> create(TicketWaitlist entry) {
        Mono<TicketWaitlist> pipeline = eventService.requireEvent(entry.getEventId())
                .flatMap(event -> {
                    if (event.getStatus() != EventStatus.ACTIVE) {
                        return Mono.error(new ConflictException(
                                "Регистрация невозможна, так как событие не активно: eventId=" + entry.getEventId()
                        ));
                    }
                    return Mono.just(event);
                })
                .then(ticketTypeService.requireTicketType(entry.getTicketTypeId()))
                .then(waitlistRepository.findByUserIdAndEventIdAndTicketTypeIdAndStatus(
                        entry.getUserId(),
                        entry.getEventId(),
                        entry.getTicketTypeId(),
                        WaitlistStatus.WAITING
                ))
                .flatMap(existing -> Mono.<TicketWaitlist>error(new ConflictException(
                        "Активная запись waitlist уже существует"
                )))
                .switchIfEmpty(Mono.defer(() -> waitlistRepository.save(entry)));
        return transactionalOperator.transactional(pipeline);
    }

    @Override
    public Mono<TicketWaitlist> getById(Long id) {
        return requireWaitlist(id);
    }

    @Override
    public Mono<Tuple2<List<TicketWaitlist>, Long>> findAll(
            Long eventId,
            Long userId,
            int page,
            int size,
            AuthenticatedUser actor
    ) {
        Long effectiveUserId = actor.isAdmin() ? userId : actor.id();
        long offset = Pagination.offset(page, size);
        Mono<List<TicketWaitlist>> items = waitlistRepository
                .findFilteredPaged(eventId, effectiveUserId, size, offset)
                .collectList();
        Mono<Long> total = waitlistRepository.countFiltered(eventId, effectiveUserId);
        return Mono.zip(items, total);
    }

    @Override
    public Mono<TicketWaitlist> update(Long id, WaitlistStatus status, AuthenticatedUser actor) {
        return requireWaitlist(id)
                .flatMap(waitlist -> {
                    if (!actor.isAdmin() && !actor.owns(waitlist.getUserId())) {
                        return Mono.error(new ForbiddenException("Нельзя управлять чужим листом ожидания"));
                    }
                    if (!actor.isAdmin() && status != WaitlistStatus.CANCELLED) {
                        return Mono.error(new ForbiddenException(
                                "Пользователь может изменить статус заявки только на CANCELLED"
                        ));
                    }
                    waitlist.setStatus(status);
                    return waitlistRepository.save(waitlist);
                });
    }

    @Override
    public Mono<Void> delete(Long id, AuthenticatedUser actor) {
        return requireWaitlist(id)
                .flatMap(waitlist -> {
                    if (!actor.isAdmin() && !actor.owns(waitlist.getUserId())) {
                        return Mono.error(new ForbiddenException("Нельзя управлять чужим листом ожидания"));
                    }
                    return waitlistRepository.deleteById(id);
                });
    }

    private Mono<TicketWaitlist> requireWaitlist(Long id) {
        return waitlistRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Запись waitlist не найдена: id=" + id)));
    }
}
