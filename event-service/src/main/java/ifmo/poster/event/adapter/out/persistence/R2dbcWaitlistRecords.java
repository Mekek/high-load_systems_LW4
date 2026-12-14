package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.contracts.enums.WaitlistStatus;
import ifmo.poster.event.application.port.out.WaitlistRecords;
import ifmo.poster.event.domain.TicketWaitlist;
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
        return waitlists.save(toRow(waitlist)).map(R2dbcWaitlistRecords::toDomain);
    }

    @Override
    public Mono<TicketWaitlist> findById(Long id) {
        return waitlists.findById(id).map(R2dbcWaitlistRecords::toDomain);
    }

    @Override
    public Mono<TicketWaitlist> findByUserIdAndEventIdAndTicketTypeIdAndStatus(
            Long userId,
            Long eventId,
            Long ticketTypeId,
            WaitlistStatus status
    ) {
        return waitlists.findByUserIdAndEventIdAndTicketTypeIdAndStatus(userId, eventId, ticketTypeId, status)
                .map(R2dbcWaitlistRecords::toDomain);
    }

    @Override
    public Flux<TicketWaitlist> findFilteredPaged(Long eventId, Long userId, int limit, long offset) {
        return waitlists.findFilteredPaged(eventId, userId, limit, offset)
                .map(R2dbcWaitlistRecords::toDomain);
    }

    @Override
    public Mono<Long> countFiltered(Long eventId, Long userId) {
        return waitlists.countFiltered(eventId, userId);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return waitlists.deleteById(id);
    }

    private static ifmo.poster.event.adapter.out.persistence.entity.TicketWaitlist toRow(TicketWaitlist waitlist) {
        var row = new ifmo.poster.event.adapter.out.persistence.entity.TicketWaitlist();
        row.setId(waitlist.getId());
        row.setUserId(waitlist.getUserId());
        row.setEventId(waitlist.getEventId());
        row.setTicketTypeId(waitlist.getTicketTypeId());
        row.setStatus(waitlist.getStatus());
        row.setCreatedAt(waitlist.getCreatedAt());
        return row;
    }

    private static TicketWaitlist toDomain(ifmo.poster.event.adapter.out.persistence.entity.TicketWaitlist row) {
        return TicketWaitlist.restore(
                row.getId(),
                row.getUserId(),
                row.getEventId(),
                row.getTicketTypeId(),
                row.getStatus(),
                row.getCreatedAt()
        );
    }
}
