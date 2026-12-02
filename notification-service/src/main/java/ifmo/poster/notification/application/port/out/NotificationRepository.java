package ifmo.poster.notification.application.port.out;

import ifmo.poster.notification.domain.Notification;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository {
    boolean existsBySourceEventId(UUID sourceEventId);
    Notification save(Notification notification);
    Optional<Notification> findById(Long id);
    List<Notification> findAll(Long userId, int page, int size);
    long count(Long userId);
}
