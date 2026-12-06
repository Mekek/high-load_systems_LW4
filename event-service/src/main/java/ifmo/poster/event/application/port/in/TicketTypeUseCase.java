package ifmo.poster.event.application.port.in;

import ifmo.poster.event.domain.TicketType;
import java.math.BigDecimal;
import java.util.List;
import reactor.core.publisher.Mono;

public interface TicketTypeUseCase {

    Mono<TicketType> create(String typeName, BigDecimal price);

    Mono<TicketType> getById(Long id);

    Mono<List<TicketType>> findAll(int page, int size);

    Mono<TicketType> update(Long id, String typeName, BigDecimal price);

    Mono<Void> delete(Long id);
}
