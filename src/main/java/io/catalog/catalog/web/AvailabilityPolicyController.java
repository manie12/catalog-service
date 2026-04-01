package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.AvailabilityPolicy.*;
import io.catalog.catalog.service.AvailabilityPolicyService;
import io.catalog.catalog.util.AvailabilityPolicyValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @RestController
@RequestMapping(path = "/api/v1/availability-policies", produces = MediaType.APPLICATION_JSON_VALUE)
public class AvailabilityPolicyController {
    private final AvailabilityPolicyValidator validator;
    private final AvailabilityPolicyService service;

    public AvailabilityPolicyController(AvailabilityPolicyValidator validator, AvailabilityPolicyService service) {
        this.validator = validator; this.service = service;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<AvailabilityPolicyResponse>>> create(
            @Valid @RequestBody AvailabilityPolicyCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request.getRequestId());
        log.info("[createPolicy] requestId={} code={}", requestId, request.getCode());
        return service.createPolicy(requestId, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<AvailabilityPolicyResponse>>> update(
            @PathVariable UUID id, @Valid @RequestBody AvailabilityPolicyUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        log.info("[updatePolicy] requestId={} id={}", requestId, id);
        return service.updatePolicy(requestId, id, request).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }

    @GetMapping(path = "/{id}")
    public Mono<ResponseEntity<HttpResponse<AvailabilityPolicyResponse>>> get(
            @PathVariable UUID id, @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId) {
        String requestId = validator.resolveRequestId(headerRequestId, null);
        log.info("[getPolicy] requestId={} id={}", requestId, id);
        return service.getPolicy(requestId, id).map(r -> ResponseEntity.ok(ResponseFactory.ok(requestId, r)));
    }
}
