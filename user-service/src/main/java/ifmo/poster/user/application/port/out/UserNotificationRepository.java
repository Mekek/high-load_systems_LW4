package ifmo.poster.user.application.port.out;

import ifmo.poster.contracts.support.PageResult;
import ifmo.poster.user.domain.UserNotification;
import java.util.Optional;

public interface UserNotificationRepository {

    UserNotification save(UserNotification notification);

    Optional<UserNotification> findById(Long id);

    PageResult<UserNotification> findByUserId(Long userId, int page, int size);

    PageResult<UserNotification> findAll(int page, int size);

    void deleteById(Long id);

    void deleteByUserId(Long userId);
}
