package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.contracts.enums.WaitlistStatus;
import ifmo.poster.event.application.port.out.WaitlistRecords;
import ifmo.poster.event.domain.TicketWaitlist;
import ifmo.poster.event.adapter.out.persistence.TicketWaitlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcWaitlistRecords implements WaitlistRecords {

    private final TicketWaitlistRepository waitlists;

    @Override
    public Mono<TicketWaitlist> save(TicketWaitlist waitlist) {
        var row = PersistenceCopies.copy(waitlist, ifmo.poster.event.adapter.out.persistence.entity.TicketWaitlist::new);
        return PersistenceCopies.map(waitlists.save(row), TicketWaitlist::new);
    }

    @Override
    public Mono<TicketWaitlist> findById(Long id) {
        return PersistenceCopies.map(waitlists.findById(id), TicketWaitlist::new);
    }

    @Override
    public Mono<TicketWaitlist> findByUserIdAndEventIdAndTicketTypeIdAndStatus(
            Long userId,
            Long eventId,
            Long ticketTypeId,
            WaitlistStatus status
    ) {
        return PersistenceCopies.map(
                waitlists.findByUserIdAndEventIdAndTicketTypeIdAndStatus(userId, eventId, ticketTypeId, status),
                TicketWaitlist::new
        );
    }

    @Override
    public Flux<TicketWaitlist> findFilteredPaged(Long eventId, Long userId, int limit, long offset) {
        return PersistenceCopies.map(
                waitlists.findFilteredPaged(eventId, userId, limit, offset),
                TicketWaitlist::new
        );
    }

    @Override
    public Mono<Long> countFiltered(Long eventId, Long userId) {
        return waitlists.countFiltered(eventId, userId);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return waitlists.deleteById(id);
    }
}
