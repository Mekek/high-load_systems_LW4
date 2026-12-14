package ifmo.poster.user.adapter.out.security;

import com.nimbusds.jose.jwk.RSAKey;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.security.JwtSupport;
import ifmo.poster.user.application.AuthenticationFailedException;
import ifmo.poster.user.application.IssuedTokens;
import ifmo.poster.user.application.port.out.DecodedRefreshToken;
import ifmo.poster.user.application.port.out.TokenGateway;
import ifmo.poster.user.domain.UserAccount;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class NimbusJwtTokenGateway implements TokenGateway {

    private static final String INVALID_REFRESH_MESSAGE = "Недействительный или просроченный refresh-токен";

    private final RSAKey rsaKey;
    private final ReactiveJwtDecoder jwtDecoder;
    private final long expirationSeconds;
    private final long refreshExpirationSeconds;

    public NimbusJwtTokenGateway(
            RSAKey rsaKey,
            ReactiveJwtDecoder jwtDecoder,
            @Value("${security.jwt.expiration-seconds:3600}") long expirationSeconds,
            @Value("${security.jwt.refresh-expiration-seconds:604800}") long refreshExpirationSeconds
    ) {
        this.rsaKey = rsaKey;
        this.jwtDecoder = jwtDecoder;
        this.expirationSeconds = expirationSeconds;
        this.refreshExpirationSeconds = refreshExpirationSeconds;
    }

    @Override
    public IssuedTokens issue(UserAccount user) {
        AuthenticatedUser actor = new AuthenticatedUser(
                user.id(),
                user.userName(),
                user.role(),
                user.tokenVersion()
        );
        String accessToken = JwtSupport.encode(rsaKey, actor, Duration.ofSeconds(expirationSeconds));
        String refreshToken = JwtSupport.encodeRefresh(
                rsaKey,
                actor,
                Duration.ofSeconds(refreshExpirationSeconds)
        );
        return new IssuedTokens(accessToken, refreshToken, "Bearer", expirationSeconds);
    }

    @Override
    public Mono<DecodedRefreshToken> decodeRefresh(String refreshToken) {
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
}
