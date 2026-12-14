package ifmo.poster.event.adapter.in.web;

import ifmo.poster.contracts.enums.EventStatus;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.adapter.in.web.BulkCreateEventsRequest;
import ifmo.poster.event.adapter.in.web.CreateEventRequest;
import ifmo.poster.event.adapter.in.web.EventResponse;
import ifmo.poster.event.adapter.in.web.ModerateEventRequest;
import ifmo.poster.event.adapter.in.web.UpdateEventRequest;
import ifmo.poster.event.application.port.in.NewEvent;
import ifmo.poster.event.application.port.in.EventUseCase;
import ifmo.poster.event.domain.Event;
import ifmo.poster.security.JwtSupport;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventUseCase events;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<EventResponse> create(@Valid @RequestBody CreateEventRequest request) {
        return events.create(EventMapper.toNewEvent(request)).map(EventMapper::toResponse);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<List<EventResponse>> createBulk(@Valid @RequestBody BulkCreateEventsRequest request) {
        List<NewEvent> commands = request.events().stream().map(EventMapper::toNewEvent).toList();
        return events.createBulk(commands).map(created -> created.stream().map(EventMapper::toResponse).toList());
    }

    @DeleteMapping("/data")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<Void> clearAllData() {
        return events.clearAllData();
    }

    @GetMapping("/{id}")
    @PostAuthorize("@accessGuard.canViewEvent(returnObject.status(), authentication)")
    public Mono<EventResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return events.getById(id, JwtSupport.authenticatedUser(jwt)).map(EventMapper::toResponse);
    }

    /**
     * Infinite scroll without total count: cursor by {@code afterId}.
     */
    @GetMapping
    @PreAuthorize("@accessGuard.canFilterEventStatus(#status, authentication)")
    public Mono<List<EventResponse>> findAll(
            @RequestParam(defaultValue = "0") Long afterId,
            @RequestParam(defaultValue = "" + Pagination.DEFAULT_PAGE_SIZE) int limit,
            @RequestParam(required = false) EventStatus status,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return events.findNextBatch(afterId, limit, status, JwtSupport.authenticatedUser(jwt))
                .map(found -> found.stream().map(EventMapper::toResponse).toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<EventResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEventRequest request
    ) {
        Event draft = new Event();
        EventMapper.updateEntity(draft, request);
        return events.update(id, draft, request.tagNames()).map(EventMapper::toResponse);
    }

    @PutMapping("/{id}/moderation")
    @PreAuthorize("@accessGuard.canModerate(authentication)")
    public Mono<EventResponse> moderate(
            @PathVariable Long id,
            @Valid @RequestBody ModerateEventRequest request
    ) {
        return events.moderate(id, request.status(), request.blockReason()).map(EventMapper::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<Void> delete(@PathVariable Long id) {
        return events.delete(id);
    }
}
