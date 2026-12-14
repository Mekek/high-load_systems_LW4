package ifmo.poster.file.adapter.out.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.file.adapter.out.persistence.OutboxEventEntity;
import ifmo.poster.file.adapter.out.persistence.OutboxEventRepository;
import ifmo.poster.file.application.port.out.FileEventPublisher;
import ifmo.poster.file.domain.StoredFile;
import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class OutboxFileEventPublisher implements FileEventPublisher {

    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OutboxFileEventPublisher(
            OutboxEventRepository outboxRepository,
            ObjectMapper objectMapper
    ) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void fileUploaded(StoredFile file) {
        DomainEvent event = DomainEvent.of("FILE_UPLOADED", file.ownerId(), Map.of(
                "fileId", file.id().toString(),
                "message", "Загружен файл " + file.originalName()
        ));
        String payload = serialize(event);
        outboxRepository.save(OutboxEventEntity.pending(
                event.eventId(),
                Topics.FILE_EVENTS,
                file.ownerId().toString(),
                event.eventType(),
                payload,
                Instant.now()
        ));
    }

    private String serialize(DomainEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Не удалось сериализовать DomainEvent для outbox", ex);
        }
    }
}
