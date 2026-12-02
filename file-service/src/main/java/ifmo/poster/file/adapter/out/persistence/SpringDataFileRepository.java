package ifmo.poster.file.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataFileRepository extends JpaRepository<FileMetadataEntity, UUID> {
}
