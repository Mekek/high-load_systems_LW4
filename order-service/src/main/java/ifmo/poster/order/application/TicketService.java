package ifmo.poster.order.application;

import ifmo.poster.contracts.enums.TicketStatus;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.order.application.port.out.OwnedTicket;
import ifmo.poster.order.application.port.out.TicketQuery;
import ifmo.poster.order.dto.TicketResponse;
import ifmo.poster.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketQuery ticketQuery;

    public Mono<TicketResponse> getById(Long id, AuthenticatedUser actor) {
        return Mono.fromCallable(() -> {
                    OwnedTicket ticket = ticketQuery.findDetailedById(id)
                            .orElseThrow(() -> new ResourceNotFoundException("Билет не найден: id=" + id));
                    if (!actor.isAdmin() && !actor.owns(ticket.ownerId())) {
                        throw new AccessDeniedException("Нет доступа к чужому билету");
                    }
                    return ticket.response();
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Page<TicketResponse>> findAll(
            Long eventId,
            TicketStatus status,
            int page,
            int size,
            AuthenticatedUser actor
    ) {
        Long ownerId = actor.isAdmin() ? null : actor.id();
        return Mono.fromCallable(() -> ticketQuery.findAll(ownerId, eventId, status, page, size))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
