package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.dto.pojo.ProductContent.ProductContentCreateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductContentEntity;
import io.catalog.catalog.repository.ProductContentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductContentValidator {

    private final SharedUtils sharedUtils;
    private final ProductContentRepository productContentRepository;

    public Mono<Void> validateScopeId(ProductContentCreateRequest request) {
        ProductScopeType scopeType = request.getScopeType();
        if (scopeType == ProductScopeType.PRODUCT && request.getProductId() == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_PRODUCT_ID_REQUIRED));
        }
        if (scopeType == ProductScopeType.VARIANT && request.getProductVariantId() == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_VARIANT_ID_REQUIRED));
        }
        if (scopeType == ProductScopeType.OFFER && request.getOfferId() == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_OFFER_ID_REQUIRED));
        }
        return Mono.empty();
    }

    public Mono<Void> ensureUniqueContent(ProductContentCreateRequest request, UUID ignoreId) {
        ProductScopeType scopeType = request.getScopeType();

        Mono<ProductContentEntity> existing;
        if (scopeType == ProductScopeType.PRODUCT) {
            existing = productContentRepository.findByProductIdAndContentTypeAndLanguageCode(
                    request.getProductId(), request.getContentType(), request.getLanguageCode());
        } else if (scopeType == ProductScopeType.VARIANT) {
            existing = productContentRepository.findByProductVariantIdAndContentTypeAndLanguageCode(
                    request.getProductVariantId(), request.getContentType(), request.getLanguageCode());
        } else if (scopeType == ProductScopeType.OFFER) {
            existing = productContentRepository.findByOfferIdAndContentTypeAndLanguageCode(
                    request.getOfferId(), request.getContentType(), request.getLanguageCode());
        } else {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_SCOPE_TYPE_INVALID));
        }

        return existing.flatMap(found -> {
            if (ignoreId != null && ignoreId.equals(found.getId())) {
                return Mono.empty();
            }
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_ALREADY_EXISTS));
        }).then();
    }

    public Mono<ProductContentEntity> loadContent(UUID contentId) {
        if (contentId == null || sharedUtils.isNullOrEmptyOrBlank(contentId.toString())) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_NOT_FOUND));
        }
        return productContentRepository.findById(contentId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_CONTENT_NOT_FOUND)));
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
