package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.TicketTypeRecords;
import ifmo.poster.event.domain.TicketType;
import ifmo.poster.event.adapter.out.persistence.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class R2dbcTicketTypeRecords implements TicketTypeRecords {

    private final TicketTypeRepository ticketTypes;

    @Override
    public Mono<TicketType> save(TicketType ticketType) {
        var row = PersistenceCopies.copy(ticketType, ifmo.poster.event.adapter.out.persistence.entity.TicketType::new);
        return PersistenceCopies.map(ticketTypes.save(row), TicketType::new);
    }

    @Override
    public Mono<TicketType> findById(Long id) {
        return PersistenceCopies.map(ticketTypes.findById(id), TicketType::new);
    }

    @Override
    public Mono<TicketType> findByTypeNameIgnoreCase(String typeName) {
        return PersistenceCopies.map(ticketTypes.findByTypeNameIgnoreCase(typeName), TicketType::new);
    }

    @Override
    public Mono<Boolean> existsByTypeNameIgnoreCase(String typeName) {
        return ticketTypes.existsByTypeNameIgnoreCase(typeName);
    }

    @Override
    public Flux<TicketType> findAll() {
        return PersistenceCopies.map(ticketTypes.findAll(), TicketType::new);
    }

    @Override
    public Flux<TicketType> findAllPaged(int limit, long offset) {
        return PersistenceCopies.map(ticketTypes.findAllPaged(limit, offset), TicketType::new);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return ticketTypes.deleteById(id);
    }
}
