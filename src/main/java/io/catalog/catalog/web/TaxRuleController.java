package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.TaxRule.*;
import io.catalog.catalog.service.TaxRuleService;
import io.catalog.catalog.util.TaxRuleValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/tax-rules", produces = MediaType.APPLICATION_JSON_VALUE)
public class TaxRuleController {
    private final TaxRuleValidator validator;
    private final TaxRuleService service;

    public TaxRuleController(TaxRuleValidator validator, TaxRuleService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<TaxRuleResponse>>> create(
            @Valid @RequestBody TaxRuleCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createTaxRule] requestId={} code={}", requestId, request.getCode());
        return service.createTaxRule(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<TaxRuleResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody TaxRuleUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updateTaxRule] requestId={} id={}", requestId, id);
        return service.updateTaxRule(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<TaxRuleResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getTaxRule] requestId={} id={}", requestId, id);
        return service.getTaxRule(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
