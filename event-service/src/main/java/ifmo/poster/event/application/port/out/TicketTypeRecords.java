package ifmo.poster.event.application.port.out;

import ifmo.poster.event.domain.TicketType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TicketTypeRecords {

    Mono<TicketType> save(TicketType ticketType);

    Mono<TicketType> findById(Long id);

    Mono<TicketType> findByTypeNameIgnoreCase(String typeName);

    Mono<Boolean> existsByTypeNameIgnoreCase(String typeName);

    Flux<TicketType> findAll();

    Flux<TicketType> findAllPaged(int limit, long offset);

    Mono<Void> deleteById(Long id);
}
