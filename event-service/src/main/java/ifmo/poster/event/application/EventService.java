package ifmo.poster.event.application;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.application.port.in.EventDetails;
import ifmo.poster.event.application.port.in.EventUseCase;
import ifmo.poster.event.application.port.in.NewEvent;
import ifmo.poster.event.application.port.out.CatalogMaintenance;
import ifmo.poster.event.application.port.out.EventRecords;
import ifmo.poster.event.application.port.out.EventSettings;
import ifmo.poster.event.application.port.out.EventTagRecords;
import ifmo.poster.event.application.port.out.SeatRecords;
import ifmo.poster.event.application.port.out.TagRecords;
import ifmo.poster.event.application.port.out.TicketTypeRecords;
import ifmo.poster.event.domain.Event;
import ifmo.poster.event.domain.EventTag;
import ifmo.poster.event.domain.Seat;
import ifmo.poster.event.domain.Tag;
import ifmo.poster.security.AuthenticatedUser;
import java.util.List;
import lombok.RequiredArgsConstructor;
import ifmo.poster.contracts.exception.ForbiddenException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class EventService implements EventUseCase {

    private final EventRecords eventRepository;
    private final EventTagRecords eventTagRepository;
    private final TagRecords tagRepository;
    private final SeatRecords seatRepository;
    private final TicketTypeRecords ticketTypeRepository;
    private final TagService tagService;
    private final TransactionalOperator transactionalOperator;
    private final CatalogMaintenance catalogMaintenance;
    private final EventSettings eventSettings;

    @Override
    public Mono<EventDetails> create(NewEvent command) {
        Mono<EventDetails> pipeline = eventRepository.save(command.event())
                .flatMap(saved -> replaceTags(saved.getId(), command.tagNames()).thenReturn(saved))
                .flatMap(saved -> createDefaultSeats(saved.getId()).thenReturn(saved))
                .flatMap(this::toDetails);
        return transactionalOperator.transactional(pipeline);
    }

    @Override
    public Mono<List<EventDetails>> createBulk(List<NewEvent> events) {
        return Flux.fromIterable(events)
                .concatMap(this::create)
                .collectList();
    }

    @Override
    public Mono<Void> clearAllData() {
        return catalogMaintenance.clearAll();
    }

    @Override
    public Mono<EventDetails> getById(Long id, AuthenticatedUser actor) {
        return requireVisibleEvent(id, actor).flatMap(this::toDetails);
    }

    @Override
    public Mono<Event> getBriefById(Long id) {
        return requireEvent(id);
    }

    @Override
    public Mono<List<EventDetails>> findNextBatch(
            Long afterId,
            int limit,
            EventStatus status,
            AuthenticatedUser actor
    ) {
        Pagination.validateLimit(limit);
        if (!actor.canViewAllEvents() && status != null && status != EventStatus.ACTIVE) {
            return Mono.error(new ForbiddenException("Недостаточно прав для просмотра неактивных событий"));
        }
        EventStatus effectiveStatus = actor.canViewAllEvents() ? status : EventStatus.ACTIVE;
        long cursor = afterId == null ? 0L : afterId;
        String statusFilter = effectiveStatus == null ? null : effectiveStatus.name();
        return eventRepository.findNextBatchOfEvents(statusFilter, cursor, limit)
                .concatMap(this::toDetails)
                .collectList();
    }

    @Override
    public Mono<EventDetails> update(Long id, Event draft, List<String> tagNames) {
        Mono<EventDetails> pipeline = requireEvent(id)
                .flatMap(event -> {
                    event.setEventName(draft.getEventName());
                    event.setDescription(draft.getDescription());
                    event.setLocation(draft.getLocation());
                    event.setDateTime(draft.getDateTime());
                    event.setStatus(draft.getStatus());
                    event.setBlockReason(draft.getBlockReason());
                    return eventRepository.save(event);
                })
                .flatMap(saved -> replaceTags(saved.getId(), tagNames).thenReturn(saved))
                .flatMap(this::toDetails);
        return transactionalOperator.transactional(pipeline);
    }

    @Override
    public Mono<EventDetails> moderate(Long id, EventStatus status, String blockReason) {
        if (status != EventStatus.ACTIVE && status != EventStatus.BLOCKED) {
            return Mono.error(new ConflictException(
                    "Цензор может установить только ACTIVE или BLOCKED"
            ));
        }
        if (status == EventStatus.BLOCKED && (blockReason == null || blockReason.isBlank())) {
            return Mono.error(new IllegalArgumentException("Для блокировки требуется причина"));
        }
        return transactionalOperator.transactional(requireEvent(id)
                .flatMap(event -> {
                    event.setStatus(status);
                    event.setBlockReason(status == EventStatus.BLOCKED ? blockReason.trim() : null);
                    return eventRepository.save(event);
                })
                .flatMap(this::toDetails));
    }

    @Override
    public Mono<Void> delete(Long id) {
        Mono<Void> pipeline = requireEvent(id)
                .flatMap(event -> eventTagRepository.deleteByEventId(event.getId()).thenReturn(event))
                .flatMap(event -> eventRepository.deleteById(event.getId()));
        return transactionalOperator.transactional(pipeline);
    }

    Mono<Event> requireVisibleEvent(Long id, AuthenticatedUser actor) {
        return requireEvent(id).flatMap(event -> {
            if (!actor.canViewAllEvents() && event.getStatus() != EventStatus.ACTIVE) {
                return Mono.error(new ForbiddenException("Недостаточно прав для просмотра события"));
            }
            return Mono.just(event);
        });
    }

    Mono<Event> requireEvent(Long id) {
        return eventRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Событие не найдено: id=" + id)));
    }

    private Mono<Void> replaceTags(Long eventId, List<String> tagNames) {
        List<String> names = tagNames == null ? List.of() : tagNames;
        return eventTagRepository.deleteByEventId(eventId)
                .thenMany(Flux.fromIterable(names)
                        .map(String::trim)
                        .filter(name -> !name.isBlank())
                        .distinct(String::toLowerCase)
                        .concatMap(tagService::findOrCreateByName)
                        .concatMap(tag -> eventTagRepository.save(new EventTag(eventId, tag.getId()))))
                .then();
    }

    private Mono<Void> createDefaultSeats(Long eventId) {
        int seatsPerType = eventSettings.defaultSeatsPerTicketType();
        return ticketTypeRepository.findAll()
                .concatMap(ticketType -> Flux.range(1, seatsPerType)
                        .concatMap(number -> {
                            Seat seat = new Seat();
                            seat.setEventId(eventId);
                            seat.setTicketTypeId(ticketType.getId());
                            seat.setNumber(number);
                            seat.setRow("A");
                            seat.setSectorName(ticketType.getTypeName());
                            return seatRepository.save(seat);
                        }))
                .then();
    }

    private Mono<EventDetails> toDetails(Event event) {
        return eventTagRepository.findTagIdsByEventId(event.getId())
                .concatMap(tagRepository::findById)
                .collectList()
                .map(tags -> new EventDetails(event, tags));
    }
}
