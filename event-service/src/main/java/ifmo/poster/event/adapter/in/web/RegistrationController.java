package ifmo.poster.event.adapter.in.web;

import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.adapter.in.web.CreateRegistrationRequest;
import ifmo.poster.event.adapter.in.web.RegistrationResponse;
import ifmo.poster.event.adapter.in.web.UpdateRegistrationRequest;
import ifmo.poster.event.application.port.in.RegistrationUseCase;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.security.JwtSupport;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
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
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationUseCase registrations;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@accessGuard.canManageParticipantRecord(#request.userId(), authentication)")
    public Mono<RegistrationResponse> create(@Valid @RequestBody CreateRegistrationRequest request) {
        return registrations.create(RegistrationMapper.toEntity(request)).map(RegistrationMapper::toResponse);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessGuard.canParticipateInEvents(authentication)")
    @PostAuthorize("@accessGuard.canManageParticipantRecord(returnObject.userId(), authentication)")
    public Mono<RegistrationResponse> getById(@PathVariable Long id) {
        return registrations.getById(id).map(RegistrationMapper::toResponse);
    }

    @GetMapping
    @PreAuthorize("@accessGuard.canFilterParticipantRecords(#userId, authentication)")
    public Mono<List<RegistrationResponse>> findAll(
            @RequestParam(required = false) Long eventId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Pagination.DEFAULT_PAGE_SIZE) int size,
            ServerHttpResponse response,
            @AuthenticationPrincipal Jwt jwt
    ) {
        AuthenticatedUser actor = JwtSupport.authenticatedUser(jwt);
        return registrations.findAll(eventId, userId, page, size, actor)
                .doOnNext(tuple -> response.getHeaders()
                        .add(Pagination.TOTAL_COUNT_HEADER, String.valueOf(tuple.getT2())))
                .map(tuple -> tuple.getT1().stream().map(RegistrationMapper::toResponse).toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@accessGuard.canParticipateInEvents(authentication)")
    public Mono<RegistrationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRegistrationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return registrations.update(id, request.status(), JwtSupport.authenticatedUser(jwt))
                .map(RegistrationMapper::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@accessGuard.canParticipateInEvents(authentication)")
    public Mono<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return registrations.delete(id, JwtSupport.authenticatedUser(jwt));
    }
}
