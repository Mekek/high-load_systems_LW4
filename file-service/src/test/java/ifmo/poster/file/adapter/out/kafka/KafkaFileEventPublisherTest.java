package ifmo.poster.file.adapter.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.file.domain.StoredFile;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;

class KafkaFileEventPublisherTest {

    @Test
    void publishesFileUploadedEventWithOwnerAsKey() {
        @SuppressWarnings("unchecked")
        KafkaTemplate<String, DomainEvent> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaFileEventPublisher publisher = new KafkaFileEventPublisher(kafkaTemplate);
        StoredFile file = new StoredFile(UUID.randomUUID(), 9L, "photo.png", "image/png", 15L, Instant.now());

        publisher.fileUploaded(file);

        ArgumentCaptor<DomainEvent> eventCaptor = ArgumentCaptor.forClass(DomainEvent.class);
        verify(kafkaTemplate).send(eq(Topics.FILE_EVENTS), eq("9"), eventCaptor.capture());
        DomainEvent event = eventCaptor.getValue();
        assertThat(event.eventType()).isEqualTo("FILE_UPLOADED");
        assertThat(event.userId()).isEqualTo(9L);
        assertThat(event.payload()).containsEntry("fileId", file.id().toString());
        assertThat(event.payload().get("message").toString()).contains("photo.png");
    }
}
