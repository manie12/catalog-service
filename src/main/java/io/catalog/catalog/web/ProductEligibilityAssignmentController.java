package io.catalog.catalog.web;

import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentCreateRequest;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentResponse;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentUpdateRequest;
import io.catalog.catalog.service.ProductEligibilityAssignmentService;
import io.catalog.catalog.util.ProductEligibilityAssignmentValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping(path = "/api/v1/products/eligibility-assignments", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductEligibilityAssignmentController {

    private final ProductEligibilityAssignmentValidator assignmentValidator;
    private final ProductEligibilityAssignmentService assignmentService;

    public ProductEligibilityAssignmentController(ProductEligibilityAssignmentValidator assignmentValidator,
                                                  ProductEligibilityAssignmentService assignmentService) {
        this.assignmentValidator = assignmentValidator;
        this.assignmentService = assignmentService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductEligibilityAssignmentResponse>>> createAssignment(
            @Valid @RequestBody ProductEligibilityAssignmentCreateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = assignmentValidator.resolveRequestId(headerRequestId, request.getRequestId());
        logRequest("createAssignment", requestId, null, request.getScopeType() != null ? request.getScopeType().name() : null, request.getEligibilityRuleId());
        return assignmentService.createAssignment(requestId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @PutMapping(path = "/{assignmentId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ResponseEntity<HttpResponse<ProductEligibilityAssignmentResponse>>> updateAssignment(
            @PathVariable("assignmentId") UUID assignmentId,
            @Valid @RequestBody ProductEligibilityAssignmentUpdateRequest request,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = assignmentValidator.resolveRequestId(headerRequestId, request != null ? request.getRequestId() : null);
        logRequest("updateAssignment", requestId, assignmentId, null, null);
        return assignmentService.updateAssignment(requestId, assignmentId, request)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    @GetMapping(path = "/{assignmentId}")
    public Mono<ResponseEntity<HttpResponse<ProductEligibilityAssignmentResponse>>> getAssignment(
            @PathVariable("assignmentId") UUID assignmentId,
            @RequestHeader(value = "X-Request-Id", required = false) String headerRequestId
    ) {
        String requestId = assignmentValidator.resolveRequestId(headerRequestId, null);
        logRequest("getAssignment", requestId, assignmentId, null, null);
        return assignmentService.getAssignment(requestId, assignmentId)
                .map(response -> ResponseEntity.ok(ResponseFactory.ok(requestId, response)));
    }

    private void logRequest(String operation, String requestId, UUID assignmentId, String scopeType, UUID ruleId) {
        log.info("[{}] Received requestId={} assignmentId={} scopeType={} ruleId={}",
                operation, requestId, assignmentId, scopeType, ruleId);
    }
}
