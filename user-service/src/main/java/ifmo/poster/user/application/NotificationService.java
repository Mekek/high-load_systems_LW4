package ifmo.poster.user.application;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.user.application.port.out.UserAccountRepository;
import ifmo.poster.user.application.port.out.UserNotificationRepository;
import ifmo.poster.user.domain.UserNotification;
import ifmo.poster.user.dto.CreateNotificationRequest;
import ifmo.poster.user.dto.NotificationResponse;
import ifmo.poster.user.dto.UpdateNotificationRequest;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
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

    public Mono<NotificationResponse> create(CreateNotificationRequest request) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    requireUser(request.userId());
                    UserNotification saved = notifications.save(new UserNotification(
                            null,
                            request.userId(),
                            request.title().trim(),
                            request.message().trim(),
                            false,
                            LocalDateTime.now()
                    ));
                    return toResponse(saved);
                }))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<NotificationResponse> getById(Long id) {
        return Mono.fromCallable(() -> toResponse(requireNotification(id)))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Page<NotificationResponse>> findAll(Long userId, int page, int size, AuthenticatedUser actor) {
        return Mono.fromCallable(() -> {
                    Pagination.validate(page, size);
                    Long effectiveUserId = actor.isAdmin() ? userId : actor.id();
                    var pageable = PageRequest.of(page, size);
                    if (effectiveUserId != null) {
                        requireUser(effectiveUserId);
                        return notifications.findByUserId(effectiveUserId, pageable).map(this::toResponse);
                    }
                    if (!actor.isAdmin()) {
                        throw new AccessDeniedException("Нельзя просматривать чужие уведомления");
                    }
                    return notifications.findAll(pageable).map(this::toResponse);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<NotificationResponse> update(
            Long id,
            UpdateNotificationRequest request,
            AuthenticatedUser actor
    ) {
        return Mono.fromCallable(() -> transactionTemplate.execute(status -> {
                    UserNotification notification = requireNotification(id);
                    if (!actor.isAdmin() && !actor.owns(notification.userId())) {
                        throw new AccessDeniedException("Нельзя просматривать чужие уведомления");
                    }
                    if (!actor.isAdmin()
                            && (!notification.title().equals(request.title())
                            || !notification.message().equals(request.message()))) {
                        throw new AccessDeniedException(
                                "Пользователь может изменять только статус прочтения уведомления"
                        );
                    }
                    return toResponse(notifications.save(notification.withContent(
                            request.title().trim(),
                            request.message().trim(),
                            request.read()
                    )));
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

    private NotificationResponse toResponse(UserNotification notification) {
        return new NotificationResponse(
                notification.id(),
                notification.userId(),
                notification.title(),
                notification.message(),
                notification.read(),
                notification.createdAt()
        );
    }
}
