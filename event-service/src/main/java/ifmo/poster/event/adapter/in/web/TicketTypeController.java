package ifmo.poster.event.adapter.in.web;

import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.adapter.in.web.CreateTicketTypeRequest;
import ifmo.poster.event.adapter.in.web.TicketTypeResponse;
import ifmo.poster.event.adapter.in.web.UpdateTicketTypeRequest;
import ifmo.poster.event.application.port.in.TicketTypeUseCase;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ticket-types")
@RequiredArgsConstructor
public class TicketTypeController {

    private final TicketTypeUseCase ticketTypes;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<TicketTypeResponse> create(@Valid @RequestBody CreateTicketTypeRequest request) {
        return ticketTypes.create(request.typeName(), request.price()).map(TicketTypeMapper::toResponse);
    }

    @GetMapping("/{id}")
    public Mono<TicketTypeResponse> getById(@PathVariable Long id) {
        return ticketTypes.getById(id).map(TicketTypeMapper::toResponse);
    }

    @GetMapping
    public Mono<List<TicketTypeResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Pagination.DEFAULT_PAGE_SIZE) int size
    ) {
        return ticketTypes.findAll(page, size)
                .map(found -> found.stream().map(TicketTypeMapper::toResponse).toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<TicketTypeResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketTypeRequest request
    ) {
        return ticketTypes.update(id, request.typeName(), request.price()).map(TicketTypeMapper::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<Void> delete(@PathVariable Long id) {
        return ticketTypes.delete(id);
    }
}
