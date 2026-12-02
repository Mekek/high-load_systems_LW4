package ifmo.poster.file.adapter.out.storage;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.file.application.port.out.BinaryStorage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FileSystemStorageAdapter implements BinaryStorage {
    private final Path root;

    public FileSystemStorageAdapter(@Value("${file-storage.root}") Path root) {
        this.root = root.toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.root);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось создать каталог файлов", exception);
        }
    }

    @Override
    public void save(UUID id, byte[] bytes) {
        try {
            Files.write(path(id), bytes, StandardOpenOption.CREATE_NEW);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось сохранить файл", exception);
        }
    }

    @Override
    public byte[] load(UUID id) {
        try {
            return Files.readAllBytes(path(id));
        } catch (IOException exception) {
            throw new ResourceNotFoundException("Содержимое файла не найдено: id=" + id);
        }
    }

    @Override
    public void delete(UUID id) {
        try {
            Files.deleteIfExists(path(id));
        } catch (IOException ignored) {
            // Сбой очистки не скрывает исходную ошибку сохранения метаданных.
        }
    }

    private Path path(UUID id) {
        return root.resolve(id.toString()).normalize();
    }
}
