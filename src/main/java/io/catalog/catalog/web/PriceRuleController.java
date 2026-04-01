package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.PriceRule.*;
import io.catalog.catalog.service.PriceRuleService;
import io.catalog.catalog.util.PriceRuleValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/price-rules", produces = MediaType.APPLICATION_JSON_VALUE)
public class PriceRuleController {
    private final PriceRuleValidator validator;
    private final PriceRuleService service;

    public PriceRuleController(PriceRuleValidator validator, PriceRuleService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<PriceRuleResponse>>> create(
            @Valid @RequestBody PriceRuleCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createPriceRule] requestId={} priceListId={}", requestId, request.getPriceListId());
        return service.createRule(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<PriceRuleResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody PriceRuleUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updatePriceRule] requestId={} id={}", requestId, id);
        return service.updateRule(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<PriceRuleResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getPriceRule] requestId={} id={}", requestId, id);
        return service.getRule(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
