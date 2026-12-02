package ifmo.poster.file.adapter.out.persistence;

import ifmo.poster.file.application.port.out.FileMetadataRepository;
import ifmo.poster.file.domain.StoredFile;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class JpaFileMetadataAdapter implements FileMetadataRepository {
    private final SpringDataFileRepository repository;

    public JpaFileMetadataAdapter(SpringDataFileRepository repository) {
        this.repository = repository;
    }

    @Override
    public StoredFile save(StoredFile value) {
        return toDomain(repository.save(new FileMetadataEntity(value.id(), value.ownerId(),
                value.originalName(), value.contentType(), value.size(), value.createdAt())));
    }

    @Override
    public Optional<StoredFile> findById(UUID id) {
        return repository.findById(id).map(JpaFileMetadataAdapter::toDomain);
    }

    private static StoredFile toDomain(FileMetadataEntity value) {
        return new StoredFile(value.getId(), value.getOwnerId(), value.getOriginalName(),
                value.getContentType(), value.getSize(), value.getCreatedAt());
    }
}
