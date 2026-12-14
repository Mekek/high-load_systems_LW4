package ifmo.poster.notification.adapter.out.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.notification.adapter.out.persistence.OutboxEventEntity;
import ifmo.poster.notification.adapter.out.persistence.OutboxEventStore;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "outbox.relay.enabled", havingValue = "true", matchIfMissing = true)
public class NotificationOutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(NotificationOutboxRelay.class);

    private final OutboxEventStore outboxStore;
    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final int batchSize;
    private final int lockSeconds;
    private final int maxAttempts;
    private final long sendTimeoutSeconds;

    public NotificationOutboxRelay(
            OutboxEventStore outboxStore,
            KafkaTemplate<String, DomainEvent> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${outbox.relay.batch-size:100}") int batchSize,
            @Value("${outbox.relay.lock-seconds:30}") int lockSeconds,
            @Value("${outbox.relay.max-attempts:10}") int maxAttempts,
            @Value("${outbox.relay.send-timeout-seconds:10}") long sendTimeoutSeconds
    ) {
        this.outboxStore = outboxStore;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.batchSize = batchSize;
        this.lockSeconds = lockSeconds;
        this.maxAttempts = maxAttempts;
        this.sendTimeoutSeconds = sendTimeoutSeconds;
    }

    @Scheduled(fixedDelayString = "${outbox.relay.poll-delay-ms:1000}")
    public void relay() {
        List<OutboxEventEntity> batch = outboxStore.claimBatch(batchSize, lockSeconds);
        if (batch.isEmpty()) {
            return;
        }
        List<UUID> sentIds = new ArrayList<>(batch.size());
        for (OutboxEventEntity entry : batch) {
            try {
                DomainEvent event = objectMapper.readValue(entry.getPayload(), DomainEvent.class);
                kafkaTemplate.send(entry.getTopic(), entry.getPartitionKey(), event)
                        .get(sendTimeoutSeconds, TimeUnit.SECONDS);
                sentIds.add(entry.getId());
            } catch (Exception ex) {
                log.warn("Не удалось отправить outbox-событие id={} в топик {}: {}",
                        entry.getId(), entry.getTopic(), ex.getMessage());
                outboxStore.scheduleRetry(entry.getId(), maxAttempts, ex.getMessage());
            }
        }
        outboxStore.markAsSent(sentIds);
    }
}
