package ifmo.poster.file.adapter.out.persistence;

public enum OutboxStatus {
    PENDING,
    IN_PROGRESS,
    SENT,
    FAILED
}
