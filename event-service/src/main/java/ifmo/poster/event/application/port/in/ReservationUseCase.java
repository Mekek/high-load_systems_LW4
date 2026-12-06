package ifmo.poster.event.application.port.in;

import ifmo.poster.contracts.event.ReserveTicketsRequest;
import ifmo.poster.contracts.event.TicketReservationDto;
import reactor.core.publisher.Mono;

public interface ReservationUseCase {

    Mono<TicketReservationDto> reserve(ReserveTicketsRequest request);

    Mono<Void> cancel(String reservationId);
}
