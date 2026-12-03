package ifmo.poster.user.application.port.out;

import java.time.Instant;

public interface RefreshTokenRevocations {

    boolean exists(String jti);

    boolean revoke(String jti, Long userId, Instant expiresAt);

    int deleteExpiredBefore(Instant instant);
}
