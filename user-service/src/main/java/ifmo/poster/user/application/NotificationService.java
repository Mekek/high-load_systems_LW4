package ifmo.poster.user.application;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.user.application.port.out.UserAccountRepository;
import ifmo.poster.user.application.port.out.UserNotificationRepository;
import ifmo.poster.user.domain.UserNotification;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import ifmo.poster.contracts.exception.ForbiddenException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserNotificationRepository notifications;
    private final UserAccountRepository userAccounts;
    private final TransactionTemplate transactionTemplate;

    public Mono<UserNotification> create(Long userId, String title, String message) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    requireUser(userId);
                    return notifications.save(new UserNotification(
                            null,
                            userId,
                            title.trim(),
                            message.trim(),
                            false,
                            LocalDateTime.now()
                    ));
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserNotification> getById(Long id) {
        return Mono.fromCallable(() -> requireNotification(id))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<PageResult<UserNotification>> findAll(Long userId, int page, int size, AuthenticatedUser actor) {
        return Mono.fromCallable(() -> {
                    Pagination.validate(page, size);
                    Long effectiveUserId = actor.isAdmin() ? userId : actor.id();
                    if (effectiveUserId != null) {
                        requireUser(effectiveUserId);
                        return notifications.findByUserId(effectiveUserId, page, size);
                    }
                    if (!actor.isAdmin()) {
                        throw new ForbiddenException("Нельзя просматривать чужие уведомления");
                    }
                    return notifications.findAll(page, size);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserNotification> update(
            Long id,
            String title,
            String message,
            boolean read,
            AuthenticatedUser actor
    ) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    UserNotification notification = requireNotification(id);
                    if (!actor.isAdmin() && !actor.owns(notification.userId())) {
                        throw new ForbiddenException("Нельзя просматривать чужие уведомления");
                    }
                    if (!actor.isAdmin()
                            && (!notification.title().equals(title)
                            || !notification.message().equals(message))) {
                        throw new ForbiddenException(
                                "Пользователь может изменять только статус прочтения уведомления"
                        );
                    }
                    return notifications.save(notification.withContent(title.trim(), message.trim(), read));
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> delete(Long id) {
        return Mono.<Void>fromRunnable(() -> transactionTemplate.executeWithoutResult(status -> {
                    requireNotification(id);
                    notifications.deleteById(id);
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    private void requireUser(Long userId) {
        userAccounts.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: id=" + userId));
    }

    private UserNotification requireNotification(Long id) {
        return notifications.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Уведомление не найдено: id=" + id));
    }

}
