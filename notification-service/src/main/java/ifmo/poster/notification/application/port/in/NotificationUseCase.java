package ifmo.poster.notification.application.port.in;

import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.notification.domain.Notification;
import java.util.List;

public interface NotificationUseCase {
    void accept(DomainEvent event);
    Notification get(Long id, Long actorId, boolean supervisor);
    List<Notification> findAll(Long actorId, boolean supervisor, Long userId, int page, int size);
    long count(Long actorId, boolean supervisor, Long userId);
    Notification markRead(Long id, Long actorId, boolean supervisor);
}
