package ifmo.poster.file.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ifmo.poster.file.application.port.out.BinaryStorage;
import ifmo.poster.file.application.port.out.FileEventPublisher;
import ifmo.poster.file.application.port.out.FileMetadataRepository;
import ifmo.poster.file.domain.StoredFile;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import ifmo.poster.contracts.exception.ForbiddenException;

class FileApplicationServiceTest {
    private final Map<UUID, StoredFile> metadata = new HashMap<>();
    private final Map<UUID, byte[]> data = new HashMap<>();
    private final FileMetadataRepository repository = new FileMetadataRepository() {
        public StoredFile save(StoredFile file) { metadata.put(file.id(), file); return file; }
        public Optional<StoredFile> findById(UUID id) { return Optional.ofNullable(metadata.get(id)); }
    };
    private final BinaryStorage storage = new BinaryStorage() {
        public void save(UUID id, byte[] bytes) { data.put(id, bytes); }
        public byte[] load(UUID id) { return data.get(id); }
        public void delete(UUID id) { data.remove(id); }
    };
    private final FileEventPublisher events = file -> { };
    private final FileApplicationService service = new FileApplicationService(
            repository, storage, events, java.util.function.Supplier::get, 10);

    @Test
    void storesSafeNameAndReturnsContentToOwner() {
        StoredFile file = service.upload(5L, "../poster.png", "image/png", new byte[] {1, 2});
        assertThat(file.originalName()).isEqualTo("poster.png");
        assertThat(service.download(file.id(), 5L, false).bytes()).containsExactly(1, 2);
    }

    @Test
    void rejectsLargeFileAndForeignDownload() {
        assertThatThrownBy(() -> service.upload(5L, "x", null, new byte[11]))
                .isInstanceOf(IllegalArgumentException.class);
        StoredFile file = service.upload(5L, "x", null, new byte[] {1});
        assertThatThrownBy(() -> service.download(file.id(), 8L, false))
                .isInstanceOf(ForbiddenException.class);
    }
}
