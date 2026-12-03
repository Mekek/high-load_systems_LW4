package ifmo.poster.event.application.port.out;

import ifmo.poster.contracts.enums.WaitlistStatus;
import ifmo.poster.event.domain.TicketWaitlist;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface WaitlistRecords {

    Mono<TicketWaitlist> save(TicketWaitlist waitlist);

    Mono<TicketWaitlist> findById(Long id);

    Mono<TicketWaitlist> findByUserIdAndEventIdAndTicketTypeIdAndStatus(
            Long userId,
            Long eventId,
            Long ticketTypeId,
            WaitlistStatus status
    );

    Flux<TicketWaitlist> findFilteredPaged(Long eventId, Long userId, int limit, long offset);

    Mono<Long> countFiltered(Long eventId, Long userId);

    Mono<Void> deleteById(Long id);
}
