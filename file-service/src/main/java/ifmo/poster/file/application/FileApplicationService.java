package ifmo.poster.file.application;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.file.application.port.in.FileUseCase;
import ifmo.poster.file.application.port.out.BinaryStorage;
import ifmo.poster.file.application.port.out.FileEventPublisher;
import ifmo.poster.file.application.port.out.FileMetadataRepository;
import ifmo.poster.file.domain.FileContent;
import ifmo.poster.file.domain.StoredFile;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FileApplicationService implements FileUseCase {
    private final FileMetadataRepository repository;
    private final BinaryStorage storage;
    private final FileEventPublisher eventPublisher;
    private final long maxSize;

    public FileApplicationService(FileMetadataRepository repository, BinaryStorage storage,
                                  FileEventPublisher eventPublisher,
                                  @Value("${file-storage.max-bytes:10485760}") long maxSize) {
        this.repository = repository;
        this.storage = storage;
        this.eventPublisher = eventPublisher;
        this.maxSize = maxSize;
    }

    @Override
    @Transactional
    public StoredFile upload(Long ownerId, String originalName, String contentType, byte[] bytes) {
        if (bytes.length == 0 || bytes.length > maxSize) {
            throw new IllegalArgumentException("Размер файла должен быть от 1 байта до " + maxSize + " байт");
        }
        String safeName = originalName == null ? "file" : originalName.replace('\\', '/');
        safeName = safeName.substring(safeName.lastIndexOf('/') + 1).strip();
        if (safeName.isBlank()) {
            throw new IllegalArgumentException("Имя файла не должно быть пустым");
        }
        UUID id = UUID.randomUUID();
        storage.save(id, bytes);
        try {
            StoredFile saved = repository.save(new StoredFile(id, ownerId, safeName,
                    contentType == null ? "application/octet-stream" : contentType,
                    bytes.length, Instant.now()));
            eventPublisher.fileUploaded(saved);
            return saved;
        } catch (RuntimeException exception) {
            storage.delete(id);
            throw exception;
        }
    }

    @Override
    public FileContent download(UUID id, Long actorId, boolean supervisor) {
        StoredFile file = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Файл не найден: id=" + id));
        if (!supervisor && !file.ownerId().equals(actorId)) {
            throw new AccessDeniedException("Нельзя скачать чужой файл");
        }
        return new FileContent(file, storage.load(id));
    }
}
