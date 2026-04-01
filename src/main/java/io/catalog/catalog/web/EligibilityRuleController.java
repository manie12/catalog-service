package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.EligibilityRule.*;
import io.catalog.catalog.service.EligibilityRuleService;
import io.catalog.catalog.util.EligibilityRuleValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/eligibility-rules", produces = MediaType.APPLICATION_JSON_VALUE)
public class EligibilityRuleController {
    private final EligibilityRuleValidator validator;
    private final EligibilityRuleService service;

    public EligibilityRuleController(EligibilityRuleValidator validator, EligibilityRuleService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<EligibilityRuleResponse>>> create(
            @Valid @RequestBody EligibilityRuleCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createRule] requestId={} code={}", requestId, request.getCode());
        return service.createRule(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<EligibilityRuleResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody EligibilityRuleUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updateRule] requestId={} id={}", requestId, id);
        return service.updateRule(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<EligibilityRuleResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getRule] requestId={} id={}", requestId, id);
        return service.getRule(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
