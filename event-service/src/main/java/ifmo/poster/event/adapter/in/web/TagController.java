package ifmo.poster.event.adapter.in.web;

import ifmo.poster.contracts.support.Pagination;
import ifmo.poster.event.adapter.in.web.CreateTagRequest;
import ifmo.poster.event.adapter.in.web.TagResponse;
import ifmo.poster.event.adapter.in.web.UpdateTagRequest;
import ifmo.poster.event.application.port.in.TagUseCase;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagUseCase tags;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<TagResponse> create(@Valid @RequestBody CreateTagRequest request) {
        return tags.create(request.name()).map(TagMapper::toResponse);
    }

    @GetMapping("/{id}")
    public Mono<TagResponse> getById(@PathVariable Long id) {
        return tags.getById(id).map(TagMapper::toResponse);
    }

    @GetMapping
    public Mono<List<TagResponse>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "" + Pagination.DEFAULT_PAGE_SIZE) int size
    ) {
        return tags.findAll(page, size).map(found -> found.stream().map(TagMapper::toResponse).toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<TagResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTagRequest request
    ) {
        return tags.update(id, request.name()).map(TagMapper::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@accessGuard.canManageCatalog(authentication)")
    public Mono<Void> delete(@PathVariable Long id) {
        return tags.delete(id);
    }
}
