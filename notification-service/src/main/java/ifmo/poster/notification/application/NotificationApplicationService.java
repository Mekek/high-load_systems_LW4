package ifmo.poster.notification.application;

import ifmo.poster.contracts.exception.ForbiddenException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.notification.application.port.in.NotificationUseCase;
import ifmo.poster.notification.application.port.out.NotificationEventPublisher;
import ifmo.poster.notification.application.port.out.NotificationRepository;
import ifmo.poster.notification.application.port.out.TransactionRunner;
import ifmo.poster.notification.domain.Notification;
import java.time.Instant;
import java.util.List;

public class NotificationApplicationService implements NotificationUseCase {

    private final NotificationRepository repository;
    private final NotificationEventPublisher eventPublisher;
    private final TransactionRunner transactionRunner;

    public NotificationApplicationService(
            NotificationRepository repository,
            NotificationEventPublisher eventPublisher,
            TransactionRunner transactionRunner
    ) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.transactionRunner = transactionRunner;
    }

    @Override
    public void accept(DomainEvent event) {
        transactionRunner.inTransactionVoid(() -> {
            if (event.userId() == null || repository.existsBySourceEventId(event.eventId())) {
                return;
            }
            String title = switch (event.eventType()) {
                case "ORDER_CREATED" -> "Заказ создан";
                case "ORDER_CONFIRMED" -> "Заказ подтверждён";
                case "ORDER_CANCELLED" -> "Заказ отменён";
                case "FILE_UPLOADED" -> "Файл загружен";
                default -> "Новое событие";
            };
            Notification saved = repository.save(new Notification(
                    null,
                    event.eventId(),
                    event.userId(),
                    title,
                    String.valueOf(event.payload().getOrDefault("message", title)),
                    false,
                    Instant.now()
            ));
            eventPublisher.notificationCreated(saved);
        });
    }

    @Override
    public Notification get(Long id, Long actorId, boolean admin) {
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Уведомление не найдено: id=" + id));
        requireOwner(notification.userId(), actorId, admin);
        return notification;
    }

    @Override
    public List<Notification> findAll(Long actorId, boolean admin, Long userId, int page, int size) {
        Pagination.validate(page, size);
        return repository.findAll(effectiveUserId(actorId, admin, userId), page, size);
    }

    @Override
    public long count(Long actorId, boolean admin, Long userId) {
        return repository.count(effectiveUserId(actorId, admin, userId));
    }

    @Override
    public Notification markRead(Long id, Long actorId, boolean admin) {
        return transactionRunner.inTransaction(() -> repository.save(get(id, actorId, admin).markRead()));
    }

    private Long effectiveUserId(Long actorId, boolean admin, Long requestedUserId) {
        return admin ? requestedUserId : actorId;
    }

    private void requireOwner(Long userId, Long actorId, boolean admin) {
        if (!admin && !userId.equals(actorId)) {
            throw new ForbiddenException("Нельзя просматривать чужие уведомления");
        }
    }
}
