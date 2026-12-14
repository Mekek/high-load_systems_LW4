package ifmo.poster.notification.config;

import ifmo.poster.notification.application.NotificationApplicationService;
import ifmo.poster.notification.application.port.in.NotificationUseCase;
import ifmo.poster.notification.application.port.out.NotificationEventPublisher;
import ifmo.poster.notification.application.port.out.NotificationRepository;
import ifmo.poster.notification.application.port.out.TransactionRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public NotificationUseCase notificationUseCase(
            NotificationRepository repository,
            NotificationEventPublisher eventPublisher,
            TransactionRunner transactionRunner
    ) {
        return new NotificationApplicationService(repository, eventPublisher, transactionRunner);
    }
}
