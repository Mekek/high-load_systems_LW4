package ifmo.poster.event.application;

import ifmo.poster.contracts.exception.ConflictException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.application.port.in.TicketTypeUseCase;
import ifmo.poster.event.application.port.out.TicketTypeRecords;
import ifmo.poster.event.domain.TicketType;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class TicketTypeService implements TicketTypeUseCase {

    private final TicketTypeRecords ticketTypeRepository;

    @Override
    public Mono<TicketType> create(String typeName, BigDecimal price) {
        String normalized = typeName.trim();
        return ticketTypeRepository.existsByTypeNameIgnoreCase(normalized)
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new ConflictException("Тип билета уже существует: " + typeName));
                    }
                    TicketType ticketType = new TicketType();
                    ticketType.setTypeName(normalized);
                    ticketType.setPrice(price);
                    return ticketTypeRepository.save(ticketType);
                });
    }

    @Override
    public Mono<TicketType> getById(Long id) {
        return requireTicketType(id);
    }

    @Override
    public Mono<List<TicketType>> findAll(int page, int size) {
        long offset = Pagination.offset(page, size);
        return ticketTypeRepository.findAllPaged(size, offset).collectList();
    }

    @Override
    public Mono<TicketType> update(Long id, String typeName, BigDecimal price) {
        String normalized = typeName.trim();
        return requireTicketType(id)
                .flatMap(ticketType -> ticketTypeRepository.findByTypeNameIgnoreCase(normalized)
                        .flatMap(existing -> {
                            if (!existing.getId().equals(id)) {
                                return Mono.<TicketType>error(new ConflictException(
                                        "Тип билета уже существует: " + typeName
                                ));
                            }
                            return Mono.just(ticketType);
                        })
                        .switchIfEmpty(Mono.just(ticketType)))
                .flatMap(ticketType -> {
                    ticketType.setTypeName(normalized);
                    ticketType.setPrice(price);
                    return ticketTypeRepository.save(ticketType);
                });
    }

    @Override
    public Mono<Void> delete(Long id) {
        return requireTicketType(id).flatMap(ticketType -> ticketTypeRepository.deleteById(id));
    }

    Mono<TicketType> requireTicketType(Long id) {
        return ticketTypeRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Тип билета не найден: id=" + id)));
    }
}
