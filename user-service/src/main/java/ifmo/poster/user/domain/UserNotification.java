package ifmo.poster.user.domain;

import java.time.LocalDateTime;

public record UserNotification(
        Long id,
        Long userId,
        String title,
        String message,
        boolean read,
        LocalDateTime createdAt
) {

    public UserNotification withContent(String title, String message, boolean read) {
        return new UserNotification(id, userId, title, message, read, createdAt);
    }
}
