package ifmo.poster.notification.adapter.out.persistence;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxEventStore {

    private final OutboxEventRepository repository;

    public OutboxEventStore(OutboxEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public List<OutboxEventEntity> claimBatch(int batchSize, int lockSeconds) {
        return repository.claimBatch(batchSize, lockSeconds);
    }

    @Transactional
    public void markAsSent(Collection<UUID> ids) {
        if (ids != null && !ids.isEmpty()) {
            repository.markAsSent(ids);
        }
    }

    @Transactional
    public void scheduleRetry(UUID id, int maxAttempts, String error) {
        repository.scheduleRetry(id, maxAttempts, error);
    }
}
