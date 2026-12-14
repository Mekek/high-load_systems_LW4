package ifmo.poster.user.config;

import ifmo.poster.user.application.AuthService;
import ifmo.poster.user.application.NotificationService;
import ifmo.poster.user.application.UserService;
import ifmo.poster.user.application.port.out.AccountAuthentication;
import ifmo.poster.user.application.port.out.PasswordHasher;
import ifmo.poster.user.application.port.out.RefreshTokenRevocations;
import ifmo.poster.user.application.port.out.TokenGateway;
import ifmo.poster.user.application.port.out.TransactionRunner;
import ifmo.poster.user.application.port.out.UserAccountRepository;
import ifmo.poster.user.application.port.out.UserNotificationRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public UserService userService(
            UserAccountRepository userAccounts,
            UserNotificationRepository notifications,
            TransactionRunner transactionRunner,
            PasswordHasher passwordHasher
    ) {
        return new UserService(userAccounts, notifications, transactionRunner, passwordHasher);
    }

    @Bean
    public NotificationService notificationService(
            UserNotificationRepository notifications,
            UserAccountRepository userAccounts,
            TransactionRunner transactionRunner
    ) {
        return new NotificationService(notifications, userAccounts, transactionRunner);
    }

    @Bean
    public AuthService authService(
            AccountAuthentication accountAuthentication,
            TokenGateway tokenGateway,
            RefreshTokenRevocations revocations,
            TransactionRunner transactionRunner
    ) {
        return new AuthService(accountAuthentication, tokenGateway, revocations, transactionRunner);
    }
}
