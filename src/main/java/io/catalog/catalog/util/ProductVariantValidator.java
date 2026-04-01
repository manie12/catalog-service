package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductVariantEntity;
import io.catalog.catalog.repository.ProductVariantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductVariantValidator {

    private final SharedUtils sharedUtils;
    private final ProductVariantRepository productVariantRepository;

    public Mono<Void> ensureUniqueCode(String normalizedCode, UUID ignoreId) {
        if (sharedUtils.isNullOrEmptyOrBlank(normalizedCode)) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_CODE_REQUIRED));
        }
        return productVariantRepository.findByCode(normalizedCode)
                .flatMap(existing -> {
                    if (ignoreId != null && ignoreId.equals(existing.getId())) {
                        return Mono.empty();
                    }
                    return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_ALREADY_EXISTS));
                })
                .then();
    }

    public Mono<ProductVariantEntity> loadVariant(UUID variantId) {
        if (variantId == null || sharedUtils.isNullOrEmptyOrBlank(variantId.toString())) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_NOT_FOUND));
        }
        return productVariantRepository.findById(variantId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_NOT_FOUND)));
    }

    public Mono<ProductVariantEntity> loadVariantByProduct(UUID variantId, UUID productId) {
        return loadVariant(variantId)
                .flatMap(variant -> {
                    if (!productId.equals(variant.getProductId())) {
                        return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_VARIANT_MISMATCH));
                    }
                    return Mono.just(variant);
                });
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
