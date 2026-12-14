package ifmo.poster.file.adapter.out.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import ifmo.poster.contracts.messaging.DomainEvent;
import ifmo.poster.contracts.messaging.Topics;
import ifmo.poster.file.adapter.out.persistence.OutboxEventEntity;
import ifmo.poster.file.adapter.out.persistence.OutboxEventRepository;
import ifmo.poster.file.adapter.out.persistence.OutboxStatus;
import ifmo.poster.file.domain.StoredFile;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class OutboxFileEventPublisherTest {

    @Test
    void savesPendingOutboxEventWithSerializedDomainEvent() throws Exception {
        OutboxEventRepository repository = mock(OutboxEventRepository.class);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

        OutboxFileEventPublisher publisher = new OutboxFileEventPublisher(repository, objectMapper);
        UUID fileId = UUID.randomUUID();
        StoredFile file = new StoredFile(fileId, 15L, "poster.png", "image/png", 123L, Instant.now());

        publisher.fileUploaded(file);

        ArgumentCaptor<OutboxEventEntity> captor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(repository).save(captor.capture());
        OutboxEventEntity saved = captor.getValue();
        assertThat(saved.getTopic()).isEqualTo(Topics.FILE_EVENTS);
        assertThat(saved.getPartitionKey()).isEqualTo("15");
        assertThat(saved.getEventType()).isEqualTo("FILE_UPLOADED");
        assertThat(saved.getStatus()).isEqualTo(OutboxStatus.PENDING);

        DomainEvent decoded = objectMapper.readValue(saved.getPayload(), DomainEvent.class);
        assertThat(decoded.eventId()).isEqualTo(saved.getId());
        assertThat(decoded.userId()).isEqualTo(15L);
    }
}
