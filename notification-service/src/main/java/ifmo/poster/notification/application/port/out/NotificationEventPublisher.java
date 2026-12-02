package ifmo.poster.notification.application.port.out;

import ifmo.poster.notification.domain.Notification;

public interface NotificationEventPublisher {
    void notificationCreated(Notification notification);
}
