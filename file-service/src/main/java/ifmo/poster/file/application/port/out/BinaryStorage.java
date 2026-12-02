package ifmo.poster.file.application.port.out;

import java.util.UUID;

public interface BinaryStorage {
    void save(UUID id, byte[] bytes);
    byte[] load(UUID id);
    void delete(UUID id);
}
