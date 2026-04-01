package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.MarketSegment.*;
import io.catalog.catalog.service.MarketSegmentService;
import io.catalog.catalog.util.MarketSegmentValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/market-segments", produces = MediaType.APPLICATION_JSON_VALUE)
public class MarketSegmentController {
    private final MarketSegmentValidator validator;
    private final MarketSegmentService service;

    public MarketSegmentController(MarketSegmentValidator validator, MarketSegmentService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<MarketSegmentResponse>>> create(
            @Valid @RequestBody MarketSegmentCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createSegment] requestId={} code={}", requestId, request.getCode());
        return service.createSegment(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<MarketSegmentResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody MarketSegmentUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updateSegment] requestId={} id={}", requestId, id);
        return service.updateSegment(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<MarketSegmentResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getSegment] requestId={} id={}", requestId, id);
        return service.getSegment(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
