package ifmo.poster.notification.adapter.out.persistence;

import ifmo.poster.notification.application.port.out.NotificationRepository;
import ifmo.poster.notification.domain.Notification;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class JpaNotificationAdapter implements NotificationRepository {
    private final SpringDataNotificationRepository repository;

    public JpaNotificationAdapter(SpringDataNotificationRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean existsBySourceEventId(UUID sourceEventId) {
        return repository.existsBySourceEventId(sourceEventId);
    }

    @Override
    public Notification save(Notification notification) {
        return toDomain(repository.save(toEntity(notification)));
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return repository.findById(id).map(JpaNotificationAdapter::toDomain);
    }

    @Override
    public List<Notification> findAll(Long userId, int page, int size) {
        PageRequest request = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return (userId == null ? repository.findAll(request) : repository.findByUserIdOrderByCreatedAtDesc(userId, request))
                .stream().map(JpaNotificationAdapter::toDomain).toList();
    }

    @Override
    public long count(Long userId) {
        return userId == null ? repository.count() : repository.countByUserId(userId);
    }

    private static NotificationEntity toEntity(Notification value) {
        return new NotificationEntity(value.id(), value.sourceEventId(), value.userId(), value.title(),
                value.message(), value.read(), value.createdAt());
    }

    private static Notification toDomain(NotificationEntity value) {
        return new Notification(value.getId(), value.getSourceEventId(), value.getUserId(), value.getTitle(),
                value.getMessage(), value.isRead(), value.getCreatedAt());
    }
}
