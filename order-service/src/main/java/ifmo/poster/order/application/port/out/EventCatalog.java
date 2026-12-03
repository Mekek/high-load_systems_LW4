package ifmo.poster.order.application.port.out;

import ifmo.poster.contracts.event.EventBriefDto;
import ifmo.poster.contracts.event.ReserveTicketsRequest;
import ifmo.poster.contracts.event.TicketReservationDto;
import reactor.core.publisher.Mono;

public interface EventCatalog {

    Mono<EventBriefDto> getById(Long eventId);

    Mono<TicketReservationDto> reserve(ReserveTicketsRequest request);

    Mono<Void> cancelReservation(String reservationId);
}
