package ifmo.poster.user.application;

import com.nimbusds.jose.jwk.RSAKey;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.security.JwtSupport;
import ifmo.poster.user.domain.UserAccount;
import ifmo.poster.user.dto.TokenResponse;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {

    private final RSAKey rsaKey;
    private final long expirationSeconds;
    private final long refreshExpirationSeconds;

    public JwtTokenService(
            RSAKey rsaKey,
            @Value("${security.jwt.expiration-seconds:3600}") long expirationSeconds,
            @Value("${security.jwt.refresh-expiration-seconds:604800}") long refreshExpirationSeconds
    ) {
        this.rsaKey = rsaKey;
        this.expirationSeconds = expirationSeconds;
        this.refreshExpirationSeconds = refreshExpirationSeconds;
    }

    public TokenResponse issue(UserAccount user) {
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
        return new TokenResponse(accessToken, refreshToken, "Bearer", expirationSeconds);
    }
}
