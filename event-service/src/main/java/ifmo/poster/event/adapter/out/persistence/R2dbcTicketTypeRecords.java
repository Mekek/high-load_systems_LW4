package ifmo.poster.event.adapter.out.persistence;

import ifmo.poster.event.application.port.out.TicketTypeRecords;
import ifmo.poster.event.domain.TicketType;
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
        return ticketTypes.save(toRow(ticketType)).map(R2dbcTicketTypeRecords::toDomain);
    }

    @Override
    public Mono<TicketType> findById(Long id) {
        return ticketTypes.findById(id).map(R2dbcTicketTypeRecords::toDomain);
    }

    @Override
    public Mono<TicketType> findByTypeNameIgnoreCase(String typeName) {
        return ticketTypes.findByTypeNameIgnoreCase(typeName).map(R2dbcTicketTypeRecords::toDomain);
    }

    @Override
    public Mono<Boolean> existsByTypeNameIgnoreCase(String typeName) {
        return ticketTypes.existsByTypeNameIgnoreCase(typeName);
    }

    @Override
    public Flux<TicketType> findAll() {
        return ticketTypes.findAll().map(R2dbcTicketTypeRecords::toDomain);
    }

    @Override
    public Flux<TicketType> findAllPaged(int limit, long offset) {
        return ticketTypes.findAllPaged(limit, offset).map(R2dbcTicketTypeRecords::toDomain);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return ticketTypes.deleteById(id);
    }

    private static ifmo.poster.event.adapter.out.persistence.entity.TicketType toRow(TicketType ticketType) {
        var row = new ifmo.poster.event.adapter.out.persistence.entity.TicketType();
        row.setId(ticketType.getId());
        row.setTypeName(ticketType.getTypeName());
        row.setPrice(ticketType.getPrice());
        return row;
    }

    private static TicketType toDomain(ifmo.poster.event.adapter.out.persistence.entity.TicketType row) {
        return TicketType.restore(row.getId(), row.getTypeName(), row.getPrice());
    }
}
