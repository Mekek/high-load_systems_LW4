package ifmo.poster.notification.application;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.notification.application.port.in.NotificationUseCase;
import ifmo.poster.notification.application.port.out.NotificationRepository;
import ifmo.poster.notification.application.port.out.NotificationEventPublisher;
import ifmo.poster.notification.domain.Notification;
import java.time.Instant;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationApplicationService implements NotificationUseCase {

    private final NotificationRepository repository;
    private final NotificationEventPublisher eventPublisher;

    public NotificationApplicationService(NotificationRepository repository, NotificationEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public void accept(DomainEvent event) {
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
    }

    @Override
    public Notification get(Long id, Long actorId, boolean supervisor) {
        Notification notification = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Уведомление не найдено: id=" + id));
        requireOwner(notification.userId(), actorId, supervisor);
        return notification;
    }

    @Override
    public List<Notification> findAll(Long actorId, boolean supervisor, Long userId, int page, int size) {
        Pagination.validate(page, size);
        return repository.findAll(effectiveUserId(actorId, supervisor, userId), page, size);
    }

    @Override
    public long count(Long actorId, boolean supervisor, Long userId) {
        return repository.count(effectiveUserId(actorId, supervisor, userId));
    }

    @Override
    @Transactional
    public Notification markRead(Long id, Long actorId, boolean supervisor) {
        return repository.save(get(id, actorId, supervisor).markRead());
    }

    private Long effectiveUserId(Long actorId, boolean supervisor, Long requestedUserId) {
        return supervisor ? requestedUserId : actorId;
    }

    private void requireOwner(Long userId, Long actorId, boolean supervisor) {
        if (!supervisor && !userId.equals(actorId)) {
            throw new AccessDeniedException("Нельзя просматривать чужие уведомления");
        }
    }
}
