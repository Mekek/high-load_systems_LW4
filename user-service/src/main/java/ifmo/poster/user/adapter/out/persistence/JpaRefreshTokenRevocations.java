package ifmo.poster.user.adapter.out.persistence;

import ifmo.poster.user.application.port.out.RefreshTokenRevocations;
import ifmo.poster.user.adapter.out.persistence.RevokedRefreshToken;
import ifmo.poster.user.adapter.out.persistence.RevokedRefreshTokenRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JpaRefreshTokenRevocations implements RefreshTokenRevocations {

    private final RevokedRefreshTokenRepository repository;

    @Override
    public boolean exists(String jti) {
        return repository.existsById(jti);
    }

    @Override
    public boolean revoke(String jti, Long userId, Instant expiresAt) {
        try {
            repository.saveAndFlush(new RevokedRefreshToken(jti, userId, expiresAt, Instant.now()));
            return true;
        } catch (DataIntegrityViolationException ex) {
            return false;
        }
    }

    @Override
    public int deleteExpiredBefore(Instant instant) {
        return repository.deleteAllExpiredBefore(instant);
    }
}
