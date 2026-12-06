package ifmo.poster.event.application.port.in;

import ifmo.poster.event.domain.Seat;
import ifmo.poster.security.AuthenticatedUser;
import java.util.List;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

public interface SeatUseCase {

    Mono<Tuple2<List<Seat>, Long>> findByEvent(
            Long eventId,
            Long ticketTypeId,
            boolean availableOnly,
            int page,
            int size,
            AuthenticatedUser actor
    );
}
