package ifmo.poster.user.adapter.out.persistence;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.user.application.port.out.UserNotificationRepository;
import ifmo.poster.user.domain.UserNotification;
import ifmo.poster.user.adapter.out.persistence.Notification;
import ifmo.poster.user.adapter.out.persistence.User;
import ifmo.poster.user.adapter.out.persistence.NotificationRepository;
import ifmo.poster.user.adapter.out.persistence.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JpaUserNotificationAdapter implements UserNotificationRepository {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public UserNotification save(UserNotification notification) {
        Notification entity = notification.id() == null
                ? new Notification()
                : notificationRepository.findById(notification.id())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Уведомление не найдено: id=" + notification.id()));
        User user = userRepository.findById(notification.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Пользователь не найден: id=" + notification.userId()));
        entity.setUser(user);
        entity.setTitle(notification.title());
        entity.setMessage(notification.message());
        entity.setRead(notification.read());
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(notification.createdAt());
        }
        return toDomain(notificationRepository.save(entity));
    }

    @Override
    public Optional<UserNotification> findById(Long id) {
        return notificationRepository.findById(id).map(this::toDomain);
    }

    @Override
    public PageResult<UserNotification> findByUserId(Long userId, int page, int size) {
        var found = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));
        return new PageResult<>(found.getContent().stream().map(this::toDomain).toList(), found.getTotalElements());
    }

    @Override
    public PageResult<UserNotification> findAll(int page, int size) {
        var found = notificationRepository.findAll(PageRequest.of(page, size));
        return new PageResult<>(found.getContent().stream().map(this::toDomain).toList(), found.getTotalElements());
    }

    @Override
    public void deleteById(Long id) {
        notificationRepository.deleteById(id);
    }

    @Override
    public void deleteByUserId(Long userId) {
        notificationRepository.deleteByUserId(userId);
    }

    private UserNotification toDomain(Notification notification) {
        return new UserNotification(
                notification.getId(),
                notification.getUser().getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }
}
