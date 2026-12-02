package ifmo.poster.file.application.port.out;

import ifmo.poster.file.domain.StoredFile;
import java.util.Optional;
import java.util.UUID;

public interface FileMetadataRepository {
    StoredFile save(StoredFile file);
    Optional<StoredFile> findById(UUID id);
}
