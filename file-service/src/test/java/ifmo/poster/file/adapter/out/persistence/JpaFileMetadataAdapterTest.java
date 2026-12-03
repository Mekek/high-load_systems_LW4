package ifmo.poster.file.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ifmo.poster.file.domain.StoredFile;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class JpaFileMetadataAdapterTest {

    private final SpringDataFileRepository repository = mock(SpringDataFileRepository.class);
    private final JpaFileMetadataAdapter adapter = new JpaFileMetadataAdapter(repository);

    @Test
    void savesAndRestoresAllMetadata() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-01-02T03:04:05Z");
        StoredFile source = new StoredFile(id, 7L, "poster.pdf", "application/pdf", 42L, createdAt);
        when(repository.save(any(FileMetadataEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StoredFile saved = adapter.save(source);

        assertThat(saved).isEqualTo(source);
        ArgumentCaptor<FileMetadataEntity> captor = ArgumentCaptor.forClass(FileMetadataEntity.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(id);
        assertThat(captor.getValue().getOwnerId()).isEqualTo(7L);
        assertThat(captor.getValue().getOriginalName()).isEqualTo("poster.pdf");
        assertThat(captor.getValue().getContentType()).isEqualTo("application/pdf");
        assertThat(captor.getValue().getSize()).isEqualTo(42L);
        assertThat(captor.getValue().getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void findsExistingMetadataAndKeepsEmptyResult() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.now();
        FileMetadataEntity entity = new FileMetadataEntity(id, 3L, "x.txt", "text/plain", 1L, createdAt);
        when(repository.findById(id)).thenReturn(Optional.of(entity));

        assertThat(adapter.findById(id)).contains(
                new StoredFile(id, 3L, "x.txt", "text/plain", 1L, createdAt));

        UUID missing = UUID.randomUUID();
        when(repository.findById(missing)).thenReturn(Optional.empty());
        assertThat(adapter.findById(missing)).isEmpty();
    }
}
