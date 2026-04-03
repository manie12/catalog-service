package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentCreateRequest;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentResponse;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductEligibilityAssignmentEntity;
import io.catalog.catalog.repository.ProductEligibilityAssignmentRepository;
import io.catalog.catalog.service.ProductEligibilityAssignmentService;
import io.catalog.catalog.util.ProductEligibilityAssignmentValidator;
import io.r2dbc.spi.Parameters;
import io.r2dbc.spi.R2dbcType;
import io.r2dbc.spi.Row;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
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
    private final DatabaseClient db;

    public ProductEligibilityAssignmentServiceImpl(ProductEligibilityAssignmentRepository assignmentRepository,
                                                   ReactiveTx reactiveTx,
                                                   ProductEligibilityAssignmentValidator assignmentValidator,
                                                   DatabaseClient db) {
        this.assignmentRepository = assignmentRepository;
        this.reactiveTx = reactiveTx;
        this.assignmentValidator = assignmentValidator;
        this.db = db;
    }

    @Override
    public Mono<ProductEligibilityAssignmentResponse> createAssignment(String requestId,
                                                                        ProductEligibilityAssignmentCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_REQUEST_REQUIRED));
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        return assignmentValidator.validateScopeId(request)
                .then(assignmentValidator.validateEligibilityRule(request.getEligibilityRuleId()))
                .then(assignmentValidator.ensureUniqueAssignment(request, null))
                .then(Mono.defer(() -> reactiveTx.required(() -> insertAssignment(request, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createAssignment] Start requestId={} scopeType={} ruleId={}",
                        requestId, request.getScopeType(), request.getEligibilityRuleId()))
                .doOnSuccess(resp -> log.info("[createAssignment] Success requestId={} assignmentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[createAssignment] Failed requestId={} scopeType={} error={}",
                        requestId, request.getScopeType(), ex.getMessage(), ex));
    }

    private Mono<ProductEligibilityAssignmentEntity> insertAssignment(
            ProductEligibilityAssignmentCreateRequest r, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO product_eligibility_assignments
                    (scope_type, product_id, product_variant_id, offer_id,
                     eligibility_rule_id, effective_from, effective_to, created_at)
                VALUES
                    (CAST(:scopeType AS product_scope_type),
                     :productId, :productVariantId, :offerId,
                     :eligibilityRuleId, :effectiveFrom, :effectiveTo, :createdAt)
                RETURNING *
                """)
                .bind("scopeType", r.getScopeType().name())
                .bind("productId", r.getProductId() != null
                        ? r.getProductId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("productVariantId", r.getProductVariantId() != null
                        ? r.getProductVariantId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("offerId", r.getOfferId() != null
                        ? r.getOfferId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("eligibilityRuleId", r.getEligibilityRuleId())
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("createdAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductEligibilityAssignmentResponse> updateAssignment(String requestId, UUID assignmentId,
                                                                        ProductEligibilityAssignmentUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_REQUEST_REQUIRED));
        }

        return assignmentValidator.loadAssignment(assignmentId)
                .flatMap(existing -> Mono.defer(() -> reactiveTx.required(() ->
                        updateAssignment(existing, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateAssignment] Start requestId={} assignmentId={}",
                        requestId, assignmentId))
                .doOnSuccess(resp -> log.info("[updateAssignment] Success requestId={} assignmentId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[updateAssignment] Failed requestId={} assignmentId={} error={}",
                        requestId, assignmentId, ex.getMessage(), ex));
    }

    private Mono<ProductEligibilityAssignmentEntity> updateAssignment(
            ProductEligibilityAssignmentEntity existing, ProductEligibilityAssignmentUpdateRequest r) {
        return db.sql("""
                UPDATE product_eligibility_assignments
                SET effective_from = :effectiveFrom,
                    effective_to   = :effectiveTo
                WHERE id = :id
                RETURNING *
                """)
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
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
    // Helpers
    // ---------------------------------------------------------

    private ProductEligibilityAssignmentEntity mapRow(Row row) {
        return ProductEligibilityAssignmentEntity.builder()
                .id(row.get("id", UUID.class))
                .scopeType(ProductScopeType.valueOf(row.get("scope_type", String.class)))
                .productId(row.get("product_id", UUID.class))
                .productVariantId(row.get("product_variant_id", UUID.class))
                .offerId(row.get("offer_id", UUID.class))
                .eligibilityRuleId(row.get("eligibility_rule_id", UUID.class))
                .effectiveFrom(row.get("effective_from", OffsetDateTime.class))
                .effectiveTo(row.get("effective_to", OffsetDateTime.class))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .build();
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
