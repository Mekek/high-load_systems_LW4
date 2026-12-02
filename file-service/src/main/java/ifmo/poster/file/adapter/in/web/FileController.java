package ifmo.poster.file.adapter.in.web;

import ifmo.poster.file.application.port.in.FileUseCase;
import ifmo.poster.file.domain.FileContent;
import ifmo.poster.security.AuthenticatedUser;
import ifmo.poster.security.JwtSupport;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api/files")
public class FileController {
    private static final int BUFFER_LIMIT = 10 * 1024 * 1024;
    private final FileUseCase useCase;

    public FileController(FileUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<FileResponse> upload(@RequestPart("file") FilePart file, @AuthenticationPrincipal Jwt jwt) {
        AuthenticatedUser actor = JwtSupport.authenticatedUser(jwt);
        String contentType = file.headers().getContentType() == null
                ? MediaType.APPLICATION_OCTET_STREAM_VALUE : file.headers().getContentType().toString();
        return DataBufferUtils.join(file.content(), BUFFER_LIMIT)
                .map(buffer -> {
                    byte[] bytes = new byte[buffer.readableByteCount()];
                    buffer.read(bytes);
                    DataBufferUtils.release(buffer);
                    return bytes;
                })
                .flatMap(bytes -> Mono.fromCallable(() -> FileResponse.from(
                        useCase.upload(actor.id(), file.filename(), contentType, bytes)))
                        .subscribeOn(Schedulers.boundedElastic()));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<Resource>> download(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        AuthenticatedUser actor = JwtSupport.authenticatedUser(jwt);
        return Mono.fromCallable(() -> useCase.download(id, actor.id(), actor.isSupervisor()))
                .subscribeOn(Schedulers.boundedElastic())
                .map(FileController::response);
    }

    private static ResponseEntity<Resource> response(FileContent content) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(content.metadata().contentType()));
        headers.setContentLength(content.metadata().size());
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(content.metadata().originalName(), StandardCharsets.UTF_8).build());
        return new ResponseEntity<>(new ByteArrayResource(content.bytes()), headers, HttpStatus.OK);
    }
}
