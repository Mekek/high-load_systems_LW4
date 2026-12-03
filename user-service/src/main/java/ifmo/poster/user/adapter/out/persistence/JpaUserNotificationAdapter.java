package ifmo.poster.user.adapter.out.persistence;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.user.application.port.out.UserNotificationRepository;
import ifmo.poster.user.domain.UserNotification;
import ifmo.poster.user.entity.Notification;
import ifmo.poster.user.entity.User;
import ifmo.poster.user.repository.NotificationRepository;
import ifmo.poster.user.repository.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    public Page<UserNotification> findByUserId(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toDomain);
    }

    @Override
    public Page<UserNotification> findAll(Pageable pageable) {
        return notificationRepository.findAll(pageable).map(this::toDomain);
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
