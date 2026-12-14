package ifmo.poster.notification.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OutboxEventRepository extends JpaRepository<OutboxEventEntity, UUID> {
    @Query(
        value = """
            UPDATE outbox_events
            SET status = 'IN_PROGRESS',
                locked_until = now() + make_interval(secs => :lockSeconds)
            WHERE id IN (
                SELECT id FROM outbox_events
                WHERE (status = 'PENDING' AND next_attempt_at <= now())
                   OR (status = 'IN_PROGRESS' AND locked_until < now())
                ORDER BY created_at
                FOR UPDATE SKIP LOCKED
                LIMIT :limit
            )
            RETURNING *
            """, nativeQuery = true
    )
    List<OutboxEventEntity> claimBatch(@Param("limit") int limit,
                                       @Param("lockSeconds") int lockSeconds);

     @Modifying
    @Query(value = """
            UPDATE outbox_events
            SET status = 'SENT',
                locked_until = NULL,
                processed_at = now()
            WHERE id IN (:ids)
            """, nativeQuery = true)
    void markAsSent(@Param("ids") Collection<UUID> ids);

    @Modifying
    @Query(value = """
            UPDATE outbox_events
            SET attempts = attempts + 1,
                locked_until = NULL,
                last_error = :error,
                status = CASE
                    WHEN attempts + 1 >= :maxRetries THEN 'FAILED'
                    ELSE 'PENDING'
                END,
                next_attempt_at = CASE
                    WHEN attempts + 1 >= :maxRetries THEN next_attempt_at
                    ELSE now() + make_interval(secs => CAST(POWER(2, LEAST(attempts, 10)) * 5 AS INTEGER))
                END
            WHERE id = :id
            """, nativeQuery = true)
    void scheduleRetry(@Param("id") UUID id,
                       @Param("maxRetries") int maxRetries,
                       @Param("error") String error);
}
