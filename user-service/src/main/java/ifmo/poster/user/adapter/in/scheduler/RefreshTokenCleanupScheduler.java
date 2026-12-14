package ifmo.poster.user.adapter.in.scheduler;

import ifmo.poster.user.application.AuthService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenCleanupScheduler {

    private final AuthService authService;

    public RefreshTokenCleanupScheduler(AuthService authService) {
        this.authService = authService;
    }

    @Scheduled(fixedDelayString = "${security.jwt.revoked-cleanup-interval-ms:3600000}")
    public int purgeExpiredRefreshTokens() {
        return authService.purgeExpiredRefreshTokens();
    }
}
