package ifmo.poster.user.application.port.out;

import ifmo.poster.security.AuthenticatedUser;
import java.time.Instant;

public record DecodedRefreshToken(
        AuthenticatedUser user,
        String jti,
        Instant expiresAt
) {
}
