package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueCreateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductAttributeValueEntity;
import io.catalog.catalog.repository.ProductAttributeValueRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductAttributeValueValidator {

    private final SharedUtils sharedUtils;
    private final ProductAttributeValueRepository attributeValueRepository;

    public Mono<Void> ensureUniqueValue(ProductAttributeValueCreateRequest request, UUID ignoreId) {
        ProductScopeType scopeType = request.getScopeType();
        UUID definitionId = request.getAttributeDefinitionId();

        Mono<ProductAttributeValueEntity> existing;
        if (scopeType == ProductScopeType.PRODUCT) {
            existing = attributeValueRepository.findByAttributeDefinitionIdAndProductId(definitionId, request.getProductId());
        } else if (scopeType == ProductScopeType.VARIANT) {
            existing = attributeValueRepository.findByAttributeDefinitionIdAndProductVariantId(definitionId, request.getProductVariantId());
        } else if (scopeType == ProductScopeType.OFFER) {
            existing = attributeValueRepository.findByAttributeDefinitionIdAndOfferId(definitionId, request.getOfferId());
        } else {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_SCOPE_TYPE_INVALID));
        }

        return existing.flatMap(found -> {
            if (ignoreId != null && ignoreId.equals(found.getId())) {
                return Mono.empty();
            }
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_ALREADY_EXISTS));
        }).then();
    }

    public Mono<ProductAttributeValueEntity> loadAttributeValue(UUID attributeValueId) {
        if (attributeValueId == null || sharedUtils.isNullOrEmptyOrBlank(attributeValueId.toString())) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_NOT_FOUND));
        }
        return attributeValueRepository.findById(attributeValueId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_NOT_FOUND)));
    }

    public Mono<Void> validateScopeId(ProductAttributeValueCreateRequest request) {
        ProductScopeType scopeType = request.getScopeType();
        if (scopeType == ProductScopeType.PRODUCT && request.getProductId() == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_PRODUCT_ID_REQUIRED));
        }
        if (scopeType == ProductScopeType.VARIANT && request.getProductVariantId() == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_VARIANT_ID_REQUIRED));
        }
        if (scopeType == ProductScopeType.OFFER && request.getOfferId() == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_OFFER_ID_REQUIRED));
        }
        return Mono.empty();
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
