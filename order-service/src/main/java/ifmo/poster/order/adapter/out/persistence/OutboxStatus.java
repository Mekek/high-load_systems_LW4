package ifmo.poster.order.adapter.out.persistence;

public enum OutboxStatus {
    PENDING,
    IN_PROGRESS,
    SENT,
    FAILED
}
