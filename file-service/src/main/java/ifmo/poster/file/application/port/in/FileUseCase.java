package ifmo.poster.file.application.port.in;

import ifmo.poster.file.domain.FileContent;
import ifmo.poster.file.domain.StoredFile;
import java.util.UUID;

public interface FileUseCase {
    StoredFile upload(Long ownerId, String originalName, String contentType, byte[] bytes);
    FileContent download(UUID id, Long actorId, boolean supervisor);
}
