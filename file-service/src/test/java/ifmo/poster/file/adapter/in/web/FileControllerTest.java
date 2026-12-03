package ifmo.poster.file.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ifmo.poster.contracts.exception.ResourceNotFoundException;
import ifmo.poster.file.application.port.in.FileUseCase;
import ifmo.poster.file.domain.FileContent;
import ifmo.poster.file.domain.StoredFile;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.core.io.buffer.DataBufferLimitException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import reactor.core.publisher.Flux;

class FileControllerTest {

    private final FileUseCase useCase = mock(FileUseCase.class);
    private final FileController controller = new FileController(useCase);

    @Test
    void uploadsMultipartFileForAuthenticatedUser() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.now();
        StoredFile stored = new StoredFile(id, 5L, "note.txt", "text/plain", 3L, createdAt);
        FilePart part = mock(FilePart.class);
        HttpHeaders partHeaders = new HttpHeaders();
        partHeaders.setContentType(MediaType.TEXT_PLAIN);
        when(part.headers()).thenReturn(partHeaders);
        when(part.filename()).thenReturn("note.txt");
        when(part.content()).thenReturn(Flux.just(
                DefaultDataBufferFactory.sharedInstance.wrap(new byte[] {1, 2, 3})));
        when(useCase.upload(eq(5L), eq("note.txt"), eq("text/plain"), any(byte[].class)))
                .thenReturn(stored);

        FileResponse response = controller.upload(part, jwt(5L, "USER")).block();

        assertThat(response).isEqualTo(new FileResponse(id, 5L, "note.txt", "text/plain", 3L, createdAt));
        verify(useCase).upload(eq(5L), eq("note.txt"), eq("text/plain"), any(byte[].class));
    }

    @Test
    void downloadsFileWithOriginalHeadersForAdmin() throws Exception {
        UUID id = UUID.randomUUID();
        StoredFile stored = new StoredFile(id, 5L, "report.pdf", "application/pdf", 2L, Instant.now());
        when(useCase.download(id, 1L, true)).thenReturn(new FileContent(stored, new byte[] {4, 5}));

        ResponseEntity<org.springframework.core.io.Resource> response =
                controller.download(id, jwt(1L, "ADMIN")).block();

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PDF);
        assertThat(response.getHeaders().getContentLength()).isEqualTo(2L);
        assertThat(response.getHeaders().getContentDisposition().getFilename()).isEqualTo("report.pdf");
        assertThat(response.getBody().getInputStream().readAllBytes()).containsExactly(4, 5);
    }

    @Test
    void exceptionHandlerCreatesExpectedProblemDetails() {
        FileExceptionHandler handler = new FileExceptionHandler();

        assertThat(handler.notFound(new ResourceNotFoundException("missing")).getStatus()).isEqualTo(404);
        assertThat(handler.forbidden(new AccessDeniedException("denied")).getStatus()).isEqualTo(403);
        assertThat(handler.badRequest(new IllegalArgumentException("bad")).getStatus()).isEqualTo(400);
        assertThat(handler.badRequest(new DataBufferLimitException("too large")).getStatus()).isEqualTo(400);
    }

    private static Jwt jwt(long userId, String role) {
        return Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("test-user")
                .claim("userId", userId)
                .claim("role", role)
                .claim("type", "access")
                .build();
    }
}
