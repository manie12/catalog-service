package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.dto.pojo.ProductEligibilityAssignment.ProductEligibilityAssignmentCreateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductEligibilityAssignmentEntity;
import io.catalog.catalog.repository.EligibilityRuleRepository;
import io.catalog.catalog.repository.ProductEligibilityAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductEligibilityAssignmentValidator {

    private final SharedUtils sharedUtils;
    private final ProductEligibilityAssignmentRepository eligibilityAssignmentRepository;
    private final EligibilityRuleRepository eligibilityRuleRepository;

    public Mono<Void> validateScopeId(ProductEligibilityAssignmentCreateRequest request) {
        ProductScopeType scopeType = request.getScopeType();
        if (scopeType == ProductScopeType.PRODUCT && request.getProductId() == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_PRODUCT_ID_REQUIRED));
        }
        if (scopeType == ProductScopeType.VARIANT && request.getProductVariantId() == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_VARIANT_ID_REQUIRED));
        }
        if (scopeType == ProductScopeType.OFFER && request.getOfferId() == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_OFFER_ID_REQUIRED));
        }
        return Mono.empty();
    }

    public Mono<Void> validateEligibilityRule(UUID eligibilityRuleId) {
        return eligibilityRuleRepository.findById(eligibilityRuleId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_RULE_NOT_FOUND)))
                .then();
    }

    public Mono<Void> ensureUniqueAssignment(ProductEligibilityAssignmentCreateRequest request, UUID ignoreId) {
        ProductScopeType scopeType = request.getScopeType();
        UUID ruleId = request.getEligibilityRuleId();

        Mono<ProductEligibilityAssignmentEntity> existing;
        if (scopeType == ProductScopeType.PRODUCT) {
            existing = eligibilityAssignmentRepository.findByProductId(request.getProductId())
                    .filter(a -> ruleId.equals(a.getEligibilityRuleId()))
                    .next();
        } else if (scopeType == ProductScopeType.VARIANT) {
            existing = eligibilityAssignmentRepository.findByProductVariantId(request.getProductVariantId())
                    .filter(a -> ruleId.equals(a.getEligibilityRuleId()))
                    .next();
        } else if (scopeType == ProductScopeType.OFFER) {
            existing = eligibilityAssignmentRepository.findByOfferId(request.getOfferId())
                    .filter(a -> ruleId.equals(a.getEligibilityRuleId()))
                    .next();
        } else {
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_SCOPE_TYPE_INVALID));
        }

        return existing.flatMap(found -> {
            if (ignoreId != null && ignoreId.equals(found.getId())) {
                return Mono.empty();
            }
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_ALREADY_EXISTS));
        }).then();
    }

    public Mono<ProductEligibilityAssignmentEntity> loadAssignment(UUID assignmentId) {
        if (assignmentId == null || sharedUtils.isNullOrEmptyOrBlank(assignmentId.toString())) {
            return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_NOT_FOUND));
        }
        return eligibilityAssignmentRepository.findById(assignmentId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_ASSIGNMENT_NOT_FOUND)));
    }

    public String resolveRequestId(String headerRequestId, String payloadRequestId) {
        if (!sharedUtils.isNullOrEmptyOrBlank(payloadRequestId)) {
            return payloadRequestId;
        }
        if (!sharedUtils.isNullOrEmptyOrBlank(headerRequestId)) {
            return headerRequestId;
        }
        return UUID.randomUUID().toString();
    }
}
