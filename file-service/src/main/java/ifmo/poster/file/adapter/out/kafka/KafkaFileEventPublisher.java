package ifmo.poster.file.adapter.out.kafka;

import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.file.application.port.out.FileEventPublisher;
import ifmo.poster.file.domain.StoredFile;
import java.util.Map;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaFileEventPublisher implements FileEventPublisher {
    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public KafkaFileEventPublisher(KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void fileUploaded(StoredFile file) {
        DomainEvent event = DomainEvent.of("FILE_UPLOADED", file.ownerId(), Map.of(
                "fileId", file.id().toString(),
                "message", "Загружен файл " + file.originalName()
        ));
        kafkaTemplate.send(Topics.FILE_EVENTS, file.ownerId().toString(), event);
    }
}
