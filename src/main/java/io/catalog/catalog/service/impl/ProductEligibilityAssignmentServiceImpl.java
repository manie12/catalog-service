package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentCreateRequest;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentResponse;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductEligibilityAssignmentEntity;
import io.catalog.catalog.repository.ProductEligibilityAssignmentRepository;
import io.catalog.catalog.service.ProductEligibilityAssignmentService;
import io.catalog.catalog.util.ProductEligibilityAssignmentValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
public class ProductEligibilityAssignmentServiceImpl implements ProductEligibilityAssignmentService {

    private final ProductEligibilityAssignmentRepository assignmentRepository;
    private final ReactiveTx reactiveTx;
    private final ProductEligibilityAssignmentValidator assignmentValidator;

    public ProductEligibilityAssignmentServiceImpl(ProductEligibilityAssignmentRepository assignmentRepository,
                                                   ReactiveTx reactiveTx,
                                                   ProductEligibilityAssignmentValidator assignmentValidator) {
        this.assignmentRepository = assignmentRepository;
        this.reactiveTx = reactiveTx;
        this.assignmentValidator = assignmentValidator;
    }

    @Override
    public Mono<ProductEligibilityAssignmentResponse> createAssignment(String requestId, ProductEligibilityAssignmentCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_REQUEST_REQUIRED));
        }

        return assignmentValidator.validateScopeId(request)
                .then(assignmentValidator.validateEligibilityRule(request.getEligibilityRuleId()))
                .then(assignmentValidator.ensureUniqueAssignment(request, null))
                .then(Mono.defer(() -> reactiveTx.required(() ->
                        assignmentRepository.save(toNewEntity(request))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createAssignment] Start requestId={} scopeType={} ruleId={}",
                        requestId, request.getScopeType(), request.getEligibilityRuleId()))
                .doOnSuccess(resp -> log.info("[createAssignment] Success requestId={} assignmentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[createAssignment] Failed requestId={} scopeType={} error={}",
                        requestId, request.getScopeType(), ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductEligibilityAssignmentResponse> updateAssignment(String requestId, UUID assignmentId, ProductEligibilityAssignmentUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_REQUEST_REQUIRED));
        }

        return assignmentValidator.loadAssignment(assignmentId)
                .flatMap(existing -> Mono.defer(() -> reactiveTx.required(() ->
                        assignmentRepository.save(applyUpdates(existing, request))
                )))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateAssignment] Start requestId={} assignmentId={}",
                        requestId, assignmentId))
                .doOnSuccess(resp -> log.info("[updateAssignment] Success requestId={} assignmentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[updateAssignment] Failed requestId={} assignmentId={} error={}",
                        requestId, assignmentId, ex.getMessage(), ex));
    }

    @Override
    public Mono<ProductEligibilityAssignmentResponse> getAssignment(String requestId, UUID assignmentId) {
        return assignmentValidator.loadAssignment(assignmentId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getAssignment] Start requestId={} assignmentId={}",
                        requestId, assignmentId))
                .doOnSuccess(resp -> log.info("[getAssignment] Success requestId={} assignmentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[getAssignment] Failed requestId={} assignmentId={} error={}",
                        requestId, assignmentId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Mappers
    // ---------------------------------------------------------

    private ProductEligibilityAssignmentEntity toNewEntity(ProductEligibilityAssignmentCreateRequest request) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return ProductEligibilityAssignmentEntity.builder()
                .scopeType(request.getScopeType())
                .productId(request.getProductId())
                .productVariantId(request.getProductVariantId())
                .offerId(request.getOfferId())
                .eligibilityRuleId(request.getEligibilityRuleId())
                .effectiveFrom(request.getEffectiveFrom())
                .effectiveTo(request.getEffectiveTo())
                .createdAt(now)
                .build();
    }

    private ProductEligibilityAssignmentEntity applyUpdates(ProductEligibilityAssignmentEntity entity,
                                                            ProductEligibilityAssignmentUpdateRequest request) {
        entity.setEffectiveFrom(request.getEffectiveFrom());
        entity.setEffectiveTo(request.getEffectiveTo());
        return entity;
    }

    private ProductEligibilityAssignmentResponse toResponse(ProductEligibilityAssignmentEntity entity) {
        return ProductEligibilityAssignmentResponse.builder()
                .id(entity.getId())
                .scopeType(entity.getScopeType())
                .productId(entity.getProductId())
                .productVariantId(entity.getProductVariantId())
                .offerId(entity.getOfferId())
                .eligibilityRuleId(entity.getEligibilityRuleId())
                .effectiveFrom(entity.getEffectiveFrom())
                .effectiveTo(entity.getEffectiveTo())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
