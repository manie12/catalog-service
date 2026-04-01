package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.BundleItem.*;
import io.catalog.catalog.service.BundleItemService;
import io.catalog.catalog.util.BundleItemValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/bundle-items", produces = MediaType.APPLICATION_JSON_VALUE)
public class BundleItemController {
    private final BundleItemValidator validator;
    private final BundleItemService service;

    public BundleItemController(BundleItemValidator validator, BundleItemService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<BundleItemResponse>>> create(
            @Valid @RequestBody BundleItemCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createBundleItem] requestId={} bundleId={}", requestId, request.getBundleId());
        return service.createItem(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<BundleItemResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody BundleItemUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updateBundleItem] requestId={} id={}", requestId, id);
        return service.updateItem(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<BundleItemResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getBundleItem] requestId={} id={}", requestId, id);
        return service.getItem(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
