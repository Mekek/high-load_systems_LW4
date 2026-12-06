package ifmo.poster.event.application.port.in;

import ifmo.poster.contracts.enums.WaitlistStatus;
import ifmo.poster.event.domain.TicketWaitlist;
import ifmo.poster.security.AuthenticatedUser;
import java.util.List;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

public interface WaitlistUseCase {

    Mono<TicketWaitlist> create(TicketWaitlist entry);

    Mono<TicketWaitlist> getById(Long id);

    Mono<Tuple2<List<TicketWaitlist>, Long>> findAll(
            Long eventId, Long userId, int page, int size, AuthenticatedUser actor);

    Mono<TicketWaitlist> update(Long id, WaitlistStatus status, AuthenticatedUser actor);

    Mono<Void> delete(Long id, AuthenticatedUser actor);
}
