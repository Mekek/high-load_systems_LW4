package ifmo.poster.notification.adapter.in.web;

import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.notification.application.port.in.NotificationUseCase;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.security.JwtSupport;
import java.util.List;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationUseCase useCase;

    public NotificationController(NotificationUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/{id}")
    public Mono<NotificationResponse> get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        AuthenticatedUser actor = JwtSupport.authenticatedUser(jwt);
        return blocking(() -> NotificationResponse.from(useCase.get(id, actor.id(), actor.isSupervisor())));
    }

    @GetMapping
    public Mono<List<NotificationResponse>> findAll(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            ServerHttpResponse response,
            @AuthenticationPrincipal Jwt jwt
    ) {
        AuthenticatedUser actor = JwtSupport.authenticatedUser(jwt);
        return blocking(() -> {
            response.getHeaders().set(Pagination.TOTAL_COUNT_HEADER,
                    String.valueOf(useCase.count(actor.id(), actor.isSupervisor(), userId)));
            return useCase.findAll(actor.id(), actor.isSupervisor(), userId, page, size)
                    .stream().map(NotificationResponse::from).toList();
        });
    }

    @PatchMapping("/{id}/read")
    public Mono<NotificationResponse> markRead(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        AuthenticatedUser actor = JwtSupport.authenticatedUser(jwt);
        return blocking(() -> NotificationResponse.from(useCase.markRead(id, actor.id(), actor.isSupervisor())));
    }

    private <T> Mono<T> blocking(java.util.concurrent.Callable<T> action) {
        return Mono.fromCallable(action).subscribeOn(Schedulers.boundedElastic());
    }
}
