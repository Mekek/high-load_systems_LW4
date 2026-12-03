package ifmo.poster.user.application;

import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.security.JwtSupport;
import ifmo.poster.user.application.port.out.AccountAuthentication;
import ifmo.poster.user.application.port.out.RefreshTokenRevocations;
import ifmo.poster.user.domain.UserAccount;
import ifmo.poster.user.dto.LoginRequest;
import ifmo.poster.user.dto.RefreshTokenRequest;
import ifmo.poster.user.dto.TokenResponse;
import ifmo.poster.user.exception.AuthenticationFailedException;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class AuthService {

    private static final String INVALID_REFRESH_MESSAGE = "Недействительный или просроченный refresh-токен";
    private static final String REVOKED_REFRESH_MESSAGE = "Refresh-токен уже использован или отозван";

    private final AccountAuthentication accountAuthentication;
    private final JwtTokenService jwtTokenService;
    private final ReactiveJwtDecoder jwtDecoder;
    private final RefreshTokenRevocations revocations;
    private final TransactionTemplate transactionTemplate;

    public AuthService(
            AccountAuthentication accountAuthentication,
            JwtTokenService jwtTokenService,
            ReactiveJwtDecoder jwtDecoder,
            RefreshTokenRevocations revocations,
            TransactionTemplate transactionTemplate
    ) {
        this.accountAuthentication = accountAuthentication;
        this.jwtTokenService = jwtTokenService;
        this.jwtDecoder = jwtDecoder;
        this.revocations = revocations;
        this.transactionTemplate = transactionTemplate;
    }

    public Mono<TokenResponse> login(LoginRequest request) {
        return Mono.fromCallable(() -> jwtTokenService.issue(
                        accountAuthentication.authenticate(request.userName(), request.password())))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<TokenResponse> refresh(RefreshTokenRequest request) {
        return decodeRefreshJwt(request.refreshToken())
                .flatMap(token -> Mono.fromCallable(() -> issueRefreshedTokens(token))
                        .subscribeOn(Schedulers.boundedElastic()));
    }

    public Mono<Void> logout(RefreshTokenRequest request) {
        return decodeRefreshJwt(request.refreshToken())
                .flatMap(token -> Mono.<Void>fromRunnable(() -> revokeRefreshToken(token))
                        .subscribeOn(Schedulers.boundedElastic()));
    }

    @Scheduled(fixedDelayString = "${security.jwt.revoked-cleanup-interval-ms:3600000}")
    public int purgeExpiredRefreshTokens() {
        return revocations.deleteExpiredBefore(Instant.now());
    }

    private Mono<DecodedRefreshToken> decodeRefreshJwt(String refreshToken) {
        return jwtDecoder.decode(refreshToken)
                .onErrorMap(
                        JwtException.class,
                        ex -> new AuthenticationFailedException(INVALID_REFRESH_MESSAGE)
                )
                .flatMap(jwt -> {
                    AuthenticatedUser refreshUser;
                    try {
                        refreshUser = JwtSupport.authenticatedRefreshUser(jwt);
                    } catch (InvalidBearerTokenException ex) {
                        return Mono.error(new AuthenticationFailedException(INVALID_REFRESH_MESSAGE));
                    }
                    String jti = jwt.getId();
                    Instant expiresAt = jwt.getExpiresAt();
                    if (jti == null || jti.isBlank() || expiresAt == null) {
                        return Mono.error(new AuthenticationFailedException(INVALID_REFRESH_MESSAGE));
                    }
                    return Mono.just(new DecodedRefreshToken(refreshUser, jti, expiresAt));
                });
    }

    private TokenResponse issueRefreshedTokens(DecodedRefreshToken token) {
        return transactionTemplate.execute(status -> {
            if (revocations.exists(token.jti())) {
                throw new AuthenticationFailedException(REVOKED_REFRESH_MESSAGE);
            }
            AuthenticatedUser refreshUser = token.user();
            UserAccount account;
            try {
                account = accountAuthentication.loadByUsername(refreshUser.userName());
            } catch (UsernameNotFoundException ex) {
                throw new AuthenticationFailedException(INVALID_REFRESH_MESSAGE);
            }
            if (!refreshUser.owns(account.id())) {
                throw new AuthenticationFailedException(INVALID_REFRESH_MESSAGE);
            }
            if (account.tokenVersion() != refreshUser.tokenVersion()) {
                throw new AuthenticationFailedException("Токен отозван, выполните вход повторно");
            }
            if (!account.enabled()) {
                throw new AuthenticationFailedException("Учётная запись отключена");
            }
            if (account.locked()) {
                throw new AuthenticationFailedException("Учётная запись заблокирована");
            }
            if (!revocations.revoke(token.jti(), account.id(), token.expiresAt())) {
                throw new AuthenticationFailedException(REVOKED_REFRESH_MESSAGE);
            }
            return jwtTokenService.issue(account);
        });
    }

    private void revokeRefreshToken(DecodedRefreshToken token) {
        transactionTemplate.executeWithoutResult(status -> {
            if (revocations.exists(token.jti())) {
                return;
            }
            revocations.revoke(token.jti(), token.user().id(), token.expiresAt());
        });
    }

    private record DecodedRefreshToken(AuthenticatedUser user, String jti, Instant expiresAt) {
    }
}
