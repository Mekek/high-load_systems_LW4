package ifmo.poster.file.adapter.out.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.file.config.S3StorageProperties;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

class S3BinaryStorageAdapterTest {
    private static final String BUCKET = "test-files";

    @Mock
    private S3Client s3Client;

    private S3BinaryStorageAdapter storage;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        storage = new S3BinaryStorageAdapter(s3Client, new S3StorageProperties(
                BUCKET, "us-east-1", "http://localhost:9000", "key", "secret", true));
    }

    @Test
    void savesLoadsAndDeletesObjectByUuid() throws Exception {
        UUID id = UUID.randomUUID();
        byte[] content = {1, 2, 3};
        when(s3Client.getObjectAsBytes(any(GetObjectRequest.class)))
                .thenReturn(ResponseBytes.fromByteArray(GetObjectResponse.builder().build(), content));

        storage.save(id, content);
        assertThat(storage.load(id)).containsExactly(content);
        storage.delete(id);

        ArgumentCaptor<PutObjectRequest> putRequest = ArgumentCaptor.forClass(PutObjectRequest.class);
        ArgumentCaptor<RequestBody> requestBody = ArgumentCaptor.forClass(RequestBody.class);
        verify(s3Client).putObject(putRequest.capture(), requestBody.capture());
        assertThat(putRequest.getValue().bucket()).isEqualTo(BUCKET);
        assertThat(putRequest.getValue().key()).isEqualTo(id.toString());
        assertThat(requestBody.getValue().contentStreamProvider().newStream().readAllBytes())
                .containsExactly(content);

        ArgumentCaptor<DeleteObjectRequest> deleteRequest = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(s3Client).deleteObject(deleteRequest.capture());
        assertThat(deleteRequest.getValue().key()).isEqualTo(id.toString());
    }

    @Test
    void reportsMissingS3ObjectAsNotFound() {
        UUID id = UUID.randomUUID();
        when(s3Client.getObjectAsBytes(any(GetObjectRequest.class)))
                .thenThrow(S3Exception.builder().statusCode(404).message("missing").build());

        assertThatThrownBy(() -> storage.load(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }
}
