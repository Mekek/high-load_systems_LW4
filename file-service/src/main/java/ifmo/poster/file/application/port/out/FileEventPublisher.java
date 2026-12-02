package ifmo.poster.file.application.port.out;

import ifmo.poster.file.domain.StoredFile;

public interface FileEventPublisher {
    void fileUploaded(StoredFile file);
}
