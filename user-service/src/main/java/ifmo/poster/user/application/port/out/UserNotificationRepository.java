package ifmo.poster.user.application.port.out;

import ifmo.poster.user.domain.UserNotification;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserNotificationRepository {

    UserNotification save(UserNotification notification);

    Optional<UserNotification> findById(Long id);

    Page<UserNotification> findByUserId(Long userId, Pageable pageable);

    Page<UserNotification> findAll(Pageable pageable);

    void deleteById(Long id);

    void deleteByUserId(Long userId);
}
