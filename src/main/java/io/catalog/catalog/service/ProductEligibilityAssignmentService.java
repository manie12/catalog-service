package io.catalog.catalog.service;

import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentCreateRequest;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentResponse;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentUpdateRequest;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ProductEligibilityAssignmentService {

    Mono<ProductEligibilityAssignmentResponse> createAssignment(String requestId, ProductEligibilityAssignmentCreateRequest request);

    Mono<ProductEligibilityAssignmentResponse> updateAssignment(String requestId, UUID assignmentId, ProductEligibilityAssignmentUpdateRequest request);

    Mono<ProductEligibilityAssignmentResponse> getAssignment(String requestId, UUID assignmentId);
}
