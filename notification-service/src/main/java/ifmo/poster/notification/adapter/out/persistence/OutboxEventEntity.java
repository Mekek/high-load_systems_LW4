package ifmo.poster.notification.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
public class OutboxEventEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false, length = 128)
    private String topic;

    @Column(name = "partition_key", nullable = false, length = 128)
    private String partitionKey;

    @Column(name = "event_type", nullable = false, length = 128)
    private String eventType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private OutboxStatus status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected OutboxEventEntity() {
    }

    public static OutboxEventEntity pending(
            UUID id,
            String topic,
            String partitionKey,
            String eventType,
            String payload,
            Instant now
    ) {
        OutboxEventEntity entity = new OutboxEventEntity();
        entity.id = Objects.requireNonNull(id, "id обязателен");
        entity.topic = Objects.requireNonNull(topic, "topic обязателен");
        entity.partitionKey = Objects.requireNonNull(partitionKey, "partitionKey обязателен");
        entity.eventType = Objects.requireNonNull(eventType, "eventType обязателен");
        entity.payload = Objects.requireNonNull(payload, "payload обязателен");
        entity.status = OutboxStatus.PENDING;
        entity.attempts = 0;
        entity.nextAttemptAt = Objects.requireNonNull(now, "now обязателен");
        entity.lockedUntil = null;
        entity.createdAt = now;
        return entity;
    }

    public void markInProgress(Instant lockedUntil) {
        this.status = OutboxStatus.IN_PROGRESS;
        this.lockedUntil = Objects.requireNonNull(lockedUntil, "lockedUntil обязателен");
    }

    public void markSent() {
        this.status = OutboxStatus.SENT;
        this.lockedUntil = null;
    }

    public void scheduleRetry(Instant nextAttemptAt, int maxAttempts) {
        this.attempts += 1;
        this.lockedUntil = null;
        if (this.attempts >= maxAttempts) {
            this.status = OutboxStatus.FAILED;
        } else {
            this.status = OutboxStatus.PENDING;
            this.nextAttemptAt = Objects.requireNonNull(nextAttemptAt, "nextAttemptAt обязателен");
        }
    }

    public UUID getId() {
        return id;
    }

    public String getTopic() {
        return topic;
    }

    public String getPartitionKey() {
        return partitionKey;
    }

    public String getEventType() {
        return eventType;
    }

    public String getPayload() {
        return payload;
    }

    public OutboxStatus getStatus() {
        return status;
    }

    public int getAttempts() {
        return attempts;
    }

    public Instant getNextAttemptAt() {
        return nextAttemptAt;
    }

    public Instant getLockedUntil() {
        return lockedUntil;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public String getLastError() {
        return lastError;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
