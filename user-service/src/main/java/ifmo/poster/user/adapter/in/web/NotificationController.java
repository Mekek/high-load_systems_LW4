package ifmo.poster.user.adapter.in.web;

import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.security.JwtSupport;
import ifmo.poster.user.adapter.in.web.CreateNotificationRequest;
import ifmo.poster.user.adapter.in.web.NotificationResponse;
import ifmo.poster.user.adapter.in.web.UpdateNotificationRequest;
import ifmo.poster.user.application.NotificationService;
import ifmo.poster.user.domain.UserNotification;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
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
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<NotificationResponse> create(@Valid @RequestBody CreateNotificationRequest request) {
        return notificationService.create(request.userId(), request.title(), request.message())
                .map(NotificationController::toResponse);
    }

    @GetMapping("/{id}")
    @PostAuthorize("@accessGuard.isAdminOrOwns(returnObject.userId(), authentication)")
    public Mono<NotificationResponse> getById(@PathVariable Long id) {
        return notificationService.getById(id).map(NotificationController::toResponse);
    }

    @GetMapping
    public Mono<List<NotificationResponse>> findAll(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Pagination.DEFAULT_PAGE_SIZE) int size,
            ServerHttpResponse response,
            @AuthenticationPrincipal Jwt jwt
    ) {
        AuthenticatedUser actor = JwtSupport.authenticatedUser(jwt);
        return notificationService.findAll(userId, page, size, actor)
                .doOnNext(result -> response.getHeaders()
                        .add(Pagination.TOTAL_COUNT_HEADER, String.valueOf(result.totalElements())))
                .map(result -> result.content().stream().map(NotificationController::toResponse).toList());
    }

    @PutMapping("/{id}")
    public Mono<NotificationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateNotificationRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return notificationService.update(
                id, request.title(), request.message(), request.read(), JwtSupport.authenticatedUser(jwt)
        ).map(NotificationController::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<Void> delete(@PathVariable Long id) {
        return notificationService.delete(id);
    }

    private static NotificationResponse toResponse(UserNotification notification) {
        return new NotificationResponse(
                notification.id(),
                notification.userId(),
                notification.title(),
                notification.message(),
                notification.read(),
                notification.createdAt()
        );
    }
}
