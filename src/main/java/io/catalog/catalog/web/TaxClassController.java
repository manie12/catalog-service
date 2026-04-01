package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.TaxClass.*;
import io.catalog.catalog.service.TaxClassService;
import io.catalog.catalog.util.TaxClassValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/tax-classes", produces = MediaType.APPLICATION_JSON_VALUE)
public class TaxClassController {
    private final TaxClassValidator validator;
    private final TaxClassService service;

    public TaxClassController(TaxClassValidator validator, TaxClassService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<TaxClassResponse>>> create(
            @Valid @RequestBody TaxClassCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createTaxClass] requestId={} code={}", requestId, request.getCode());
        return service.createTaxClass(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<TaxClassResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody TaxClassUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updateTaxClass] requestId={} id={}", requestId, id);
        return service.updateTaxClass(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<TaxClassResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getTaxClass] requestId={} id={}", requestId, id);
        return service.getTaxClass(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
