package ifmo.poster.user.application;

import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.user.application.port.out.AccountAuthentication;
import ifmo.poster.user.application.port.out.DecodedRefreshToken;
import ifmo.poster.user.application.port.out.RefreshTokenRevocations;
import ifmo.poster.user.application.port.out.TokenGateway;
import ifmo.poster.user.application.port.out.TransactionRunner;
import ifmo.poster.user.domain.UserAccount;
import java.time.Instant;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

public class AuthService {

    private static final String INVALID_REFRESH_MESSAGE = "Недействительный или просроченный refresh-токен";
    private static final String REVOKED_REFRESH_MESSAGE = "Refresh-токен уже использован или отозван";

    private final AccountAuthentication accountAuthentication;
    private final TokenGateway tokenGateway;
    private final RefreshTokenRevocations revocations;
    private final TransactionRunner transactionRunner;

    public AuthService(
            AccountAuthentication accountAuthentication,
            TokenGateway tokenGateway,
            RefreshTokenRevocations revocations,
            TransactionRunner transactionRunner
    ) {
        this.accountAuthentication = accountAuthentication;
        this.tokenGateway = tokenGateway;
        this.revocations = revocations;
        this.transactionRunner = transactionRunner;
    }

    public Mono<IssuedTokens> login(String userName, String password) {
        return Mono.fromCallable(() -> tokenGateway.issue(
                        accountAuthentication.authenticate(userName, password)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<IssuedTokens> refresh(String refreshToken) {
        return tokenGateway.decodeRefresh(refreshToken)
                .flatMap(token -> Mono.fromCallable(() -> issueRefreshedTokens(token))
                        .subscribeOn(Schedulers.boundedElastic()));
    }

    public Mono<Void> logout(String refreshToken) {
        return tokenGateway.decodeRefresh(refreshToken)
                .flatMap(token -> Mono.<Void>fromRunnable(() -> revokeRefreshToken(token))
                        .subscribeOn(Schedulers.boundedElastic()));
    }

    public int purgeExpiredRefreshTokens() {
        return revocations.deleteExpiredBefore(Instant.now());
    }

    private IssuedTokens issueRefreshedTokens(DecodedRefreshToken token) {
        return transactionRunner.inTransaction(() -> {
            if (revocations.exists(token.jti())) {
                throw new AuthenticationFailedException(REVOKED_REFRESH_MESSAGE);
            }
            AuthenticatedUser refreshUser = token.user();
            UserAccount account = accountAuthentication.loadByUsername(refreshUser.userName());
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
            return tokenGateway.issue(account);
        });
    }

    private void revokeRefreshToken(DecodedRefreshToken token) {
        transactionRunner.inTransactionVoid(() -> {
            if (revocations.exists(token.jti())) {
                return;
            }
            revocations.revoke(token.jti(), token.user().id(), token.expiresAt());
        });
    }
}
