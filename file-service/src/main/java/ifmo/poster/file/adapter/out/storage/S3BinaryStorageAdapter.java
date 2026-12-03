package ifmo.poster.file.adapter.out.storage;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.file.application.port.out.BinaryStorage;
import ifmo.poster.file.config.S3StorageProperties;
import java.util.UUID;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

@Component
public class S3BinaryStorageAdapter implements BinaryStorage {
    private final S3Client s3Client;
    private final String bucket;

    public S3BinaryStorageAdapter(S3Client s3Client, S3StorageProperties properties) {
        this.s3Client = s3Client;
        this.bucket = properties.bucket();
    }

    @Override
    public void save(UUID id, byte[] bytes) {
        try {
            s3Client.putObject(PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(key(id))
                    .contentLength((long) bytes.length)
                    .build(), RequestBody.fromBytes(bytes));
        } catch (S3Exception | SdkClientException exception) {
            throw new IllegalStateException("Не удалось сохранить файл в S3", exception);
        }
    }

    @Override
    public byte[] load(UUID id) {
        try {
            return s3Client.getObjectAsBytes(GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(key(id))
                    .build()).asByteArray();
        } catch (S3Exception exception) {
            if (exception.statusCode() == 404) {
                throw notFound(id);
            }
            throw new IllegalStateException("Не удалось получить файл из S3", exception);
        } catch (SdkClientException exception) {
            throw new IllegalStateException("Не удалось получить файл из S3", exception);
        }
    }

    @Override
    public void delete(UUID id) {
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(key(id))
                    .build());
        } catch (S3Exception | SdkClientException exception) {
            // Очистка является компенсацией и не должна скрывать исходную ошибку.
        }
    }

    private static String key(UUID id) {
        return id.toString();
    }

    private static ResourceNotFoundException notFound(UUID id) {
        return new ResourceNotFoundException("Содержимое файла не найдено в S3: id=" + id);
    }
}
