package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.PriceList.*;
import io.catalog.catalog.service.PriceListService;
import io.catalog.catalog.util.PriceListValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/price-lists", produces = MediaType.APPLICATION_JSON_VALUE)
public class PriceListController {
    private final PriceListValidator validator;
    private final PriceListService service;

    public PriceListController(PriceListValidator validator, PriceListService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<PriceListResponse>>> create(
            @Valid @RequestBody PriceListCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createPriceList] requestId={} code={}", requestId, request.getCode());
        return service.createPriceList(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<PriceListResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody PriceListUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updatePriceList] requestId={} id={}", requestId, id);
        return service.updatePriceList(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<PriceListResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getPriceList] requestId={} id={}", requestId, id);
        return service.getPriceList(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
