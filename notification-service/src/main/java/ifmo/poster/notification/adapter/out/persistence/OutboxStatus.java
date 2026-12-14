package ifmo.poster.notification.adapter.out.persistence;

public enum OutboxStatus {
    PENDING,
    IN_PROGRESS,
    SENT,
    FAILED
}
