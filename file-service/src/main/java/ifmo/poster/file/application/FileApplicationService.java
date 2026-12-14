package ifmo.poster.file.application;

import ifmo.poster.contracts.exception.ForbiddenException;
import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.file.application.port.in.FileUseCase;
import ifmo.poster.file.application.port.out.BinaryStorage;
import ifmo.poster.file.application.port.out.FileEventPublisher;
import ifmo.poster.file.application.port.out.FileMetadataRepository;
import ifmo.poster.file.application.port.out.TransactionRunner;
import ifmo.poster.file.domain.FileContent;
import ifmo.poster.file.domain.StoredFile;
import java.time.Instant;
import java.util.UUID;

public class FileApplicationService implements FileUseCase {
    private final FileMetadataRepository repository;
    private final BinaryStorage storage;
    private final FileEventPublisher eventPublisher;
    private final TransactionRunner transactionRunner;
    private final long maxSize;

    public FileApplicationService(
            FileMetadataRepository repository,
            BinaryStorage storage,
            FileEventPublisher eventPublisher,
            TransactionRunner transactionRunner,
            long maxSize
    ) {
        this.repository = repository;
        this.storage = storage;
        this.eventPublisher = eventPublisher;
        this.transactionRunner = transactionRunner;
        this.maxSize = maxSize;
    }

    @Override
    public StoredFile upload(Long ownerId, String originalName, String contentType, byte[] bytes) {
        if (bytes.length == 0 || bytes.length > maxSize) {
            throw new IllegalArgumentException("Размер файла должен быть от 1 байта до " + maxSize + " байт");
        }
        String safeName = originalName == null ? "file" : originalName.replace('\\', '/');
        safeName = safeName.substring(safeName.lastIndexOf('/') + 1).strip();
        if (safeName.isBlank()) {
            throw new IllegalArgumentException("Имя файла не должно быть пустым");
        }
        String resolvedName = safeName;
        UUID id = UUID.randomUUID();
        storage.save(id, bytes);
        try {
            return transactionRunner.inTransaction(() -> {
                StoredFile saved = repository.save(new StoredFile(
                        id,
                        ownerId,
                        resolvedName,
                        contentType == null ? "application/octet-stream" : contentType,
                        bytes.length,
                        Instant.now()
                ));
                eventPublisher.fileUploaded(saved);
                return saved;
            });
        } catch (RuntimeException exception) {
            storage.delete(id);
            throw exception;
        }
    }

    @Override
    public FileContent download(UUID id, Long actorId, boolean admin) {
        StoredFile file = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Файл не найден: id=" + id));
        if (!admin && !file.ownerId().equals(actorId)) {
            throw new ForbiddenException("Нельзя скачать чужой файл");
        }
        return new FileContent(file, storage.load(id));
    }
}
