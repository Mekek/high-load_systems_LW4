package ifmo.poster.file.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "files")
public class FileMetadataEntity {
    @Id
    private UUID id;
    @Column(name = "owner_id", nullable = false)
    private Long ownerId;
    @Column(name = "original_name", nullable = false)
    private String originalName;
    @Column(name = "content_type", nullable = false)
    private String contentType;
    @Column(nullable = false)
    private long size;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected FileMetadataEntity() {
    }

    public FileMetadataEntity(UUID id, Long ownerId, String originalName, String contentType,
                              long size, Instant createdAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.originalName = originalName;
        this.contentType = contentType;
        this.size = size;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public Long getOwnerId() { return ownerId; }
    public String getOriginalName() { return originalName; }
    public String getContentType() { return contentType; }
    public long getSize() { return size; }
    public Instant getCreatedAt() { return createdAt; }
}
