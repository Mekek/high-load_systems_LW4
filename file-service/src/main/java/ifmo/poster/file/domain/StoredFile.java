package ifmo.poster.file.domain;

import java.time.Instant;
import java.util.UUID;

public record StoredFile(UUID id, Long ownerId, String originalName, String contentType,
                         long size, Instant createdAt) {
}
