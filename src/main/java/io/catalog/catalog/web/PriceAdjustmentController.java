package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.PriceAdjustment.*;
import io.catalog.catalog.service.PriceAdjustmentService;
import io.catalog.catalog.util.PriceAdjustmentValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/price-adjustments", produces = MediaType.APPLICATION_JSON_VALUE)
public class PriceAdjustmentController {
    private final PriceAdjustmentValidator validator;
    private final PriceAdjustmentService service;

    public PriceAdjustmentController(PriceAdjustmentValidator validator, PriceAdjustmentService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<PriceAdjustmentResponse>>> create(
            @Valid @RequestBody PriceAdjustmentCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createAdjustment] requestId={} ruleId={}", requestId, request.getPriceRuleId());
        return service.createAdjustment(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<PriceAdjustmentResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody PriceAdjustmentUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updateAdjustment] requestId={} id={}", requestId, id);
        return service.updateAdjustment(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<PriceAdjustmentResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getAdjustment] requestId={} id={}", requestId, id);
        return service.getAdjustment(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
