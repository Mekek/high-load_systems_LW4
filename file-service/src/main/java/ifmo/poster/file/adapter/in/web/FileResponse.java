package ifmo.poster.file.adapter.in.web;

import ifmo.poster.file.domain.StoredFile;
import java.time.Instant;
import java.util.UUID;

public record FileResponse(UUID id, Long ownerId, String originalName, String contentType,
                           long size, Instant createdAt) {
    static FileResponse from(StoredFile value) {
        return new FileResponse(value.id(), value.ownerId(), value.originalName(),
                value.contentType(), value.size(), value.createdAt());
    }
}
