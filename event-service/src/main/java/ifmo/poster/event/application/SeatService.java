package ifmo.poster.event.application;

import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.application.port.in.SeatUseCase;
import ifmo.poster.event.application.port.out.SeatRecords;
import ifmo.poster.event.domain.Seat;
import ifmo.poster.security.AuthenticatedUser;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuple2;

@Service
@RequiredArgsConstructor
public class SeatService implements SeatUseCase {

    private final SeatRecords seatRepository;
    private final EventService eventService;

    @Override
    public Mono<Tuple2<List<Seat>, Long>> findByEvent(
            Long eventId,
            Long ticketTypeId,
            boolean availableOnly,
            int page,
            int size,
            AuthenticatedUser actor
    ) {
        Pagination.validate(page, size);
        long offset = Pagination.offset(page, size);
        return eventService.requireVisibleEvent(eventId, actor).then(Mono.defer(() -> {
            Mono<List<Seat>> items = (availableOnly
                    ? seatRepository.findAvailablePaged(eventId, ticketTypeId, size, offset)
                    : seatRepository.findPaged(eventId, ticketTypeId, size, offset))
                    .collectList();
            Mono<Long> total = availableOnly
                    ? seatRepository.countAvailable(eventId, ticketTypeId)
                    : seatRepository.countPaged(eventId, ticketTypeId);
            return Mono.zip(items, total);
        }));
    }
}
