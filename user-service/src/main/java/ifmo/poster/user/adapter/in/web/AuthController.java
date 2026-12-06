package ifmo.poster.user.adapter.in.web;

import ifmo.poster.user.adapter.in.web.LoginRequest;
import ifmo.poster.user.adapter.in.web.RefreshTokenRequest;
import ifmo.poster.user.adapter.in.web.TokenResponse;
import ifmo.poster.user.application.AuthService;
import ifmo.poster.user.application.IssuedTokens;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @SecurityRequirements
    @PostMapping("/login")
    public Mono<ResponseEntity<TokenResponse>> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request.userName(), request.password())
                .map(AuthController::toResponse)
                .map(ResponseEntity::ok);
    }

    @SecurityRequirements
    @PostMapping("/refresh")
    public Mono<ResponseEntity<TokenResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request.refreshToken())
                .map(AuthController::toResponse)
                .map(ResponseEntity::ok);
    }

    @SecurityRequirements
    @PostMapping("/logout")
    public Mono<ResponseEntity<Void>> logout(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.logout(request.refreshToken()).thenReturn(ResponseEntity.noContent().build());
    }

    private static TokenResponse toResponse(IssuedTokens tokens) {
        return new TokenResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                tokens.tokenType(),
                tokens.expiresIn()
        );
    }
}
