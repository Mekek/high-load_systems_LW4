package ifmo.poster.user.adapter.in.web;

import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.user.adapter.in.web.BulkCreateUsersRequest;
import ifmo.poster.user.adapter.in.web.ChangePasswordRequest;
import ifmo.poster.user.adapter.in.web.CreateUserRequest;
import ifmo.poster.user.adapter.in.web.UpdateUserRequest;
import ifmo.poster.user.adapter.in.web.UpdateUserStatusRequest;
import ifmo.poster.user.adapter.in.web.UserResponse;
import ifmo.poster.user.application.NewAccount;
import ifmo.poster.user.application.UserService;
import ifmo.poster.user.domain.UserAccount;
import ifmo.poster.security.JwtSupport;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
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
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        return userService.create(new NewAccount(
                request.userName(), request.email(), request.password(), request.role()
        )).map(UserController::toResponse);
    }

    @PostMapping("/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<List<UserResponse>> createBulk(@Valid @RequestBody BulkCreateUsersRequest request) {
        List<NewAccount> accounts = request.users().stream()
                .map(user -> new NewAccount(user.userName(), user.email(), user.password(), user.role()))
                .toList();
        return userService.createBulk(accounts)
                .map(created -> created.stream().map(UserController::toResponse).toList());
    }

    @DeleteMapping("/data")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<Void> clearAllData() {
        return userService.clearAllData();
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Mono<UserResponse> currentUser(@AuthenticationPrincipal Jwt jwt) {
        AuthenticatedUser actor = JwtSupport.authenticatedUser(jwt);
        return userService.getById(actor.id()).map(UserController::toResponse);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("isAuthenticated()")
    public Mono<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        AuthenticatedUser actor = JwtSupport.authenticatedUser(jwt);
        return userService.changePassword(actor.id(), request.currentPassword(), request.newPassword());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@accessGuard.isAdminOrOwns(#id, authentication)")
    public Mono<UserResponse> getById(@PathVariable Long id) {
        return userService.getById(id).map(UserController::toResponse);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<List<UserResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Pagination.DEFAULT_PAGE_SIZE) int size,
            ServerHttpResponse response
    ) {
        return userService.findAll(page, size)
                .doOnNext(result -> response.getHeaders()
                        .add(Pagination.TOTAL_COUNT_HEADER, String.valueOf(result.totalElements())))
                .map(result -> result.content().stream().map(UserController::toResponse).toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@accessGuard.isAdminOrOwns(#id, authentication)")
    public Mono<UserResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return userService.update(
                id, request.userName(), request.email(), request.role(), JwtSupport.authenticatedUser(jwt)
        ).map(UserController::toResponse);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<UserResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        return userService.updateStatus(id, request.enabled(), request.locked()).map(UserController::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<Void> delete(@PathVariable Long id) {
        return userService.delete(id);
    }

    private static UserResponse toResponse(UserAccount account) {
        return new UserResponse(
                account.id(),
                account.userName(),
                account.email(),
                account.role(),
                account.enabled(),
                account.locked()
        );
    }
}
