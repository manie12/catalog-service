package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductTypeEntity;
import io.catalog.catalog.repository.ProductTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductTypeValidator {

    private final SharedUtils sharedUtils;
    private final ProductTypeRepository productTypeRepository;

    public Mono<Void> ensureUniqueCode(String normalizedCode, UUID ignoreId) {
        if (sharedUtils.isNullOrEmptyOrBlank(normalizedCode)) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_TYPE_CODE_REQUIRED));
        }
        return productTypeRepository.findByCode(normalizedCode)
                .flatMap(existing -> {
                    if (ignoreId != null && ignoreId.equals(existing.getId())) {
                        return Mono.empty();
                    }
                    return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_TYPE_ALREADY_EXISTS));
                })
                .then();
    }

    public Mono<ProductTypeEntity> loadProductType(UUID productTypeId) {
        if (productTypeId == null || sharedUtils.isNullOrEmptyOrBlank(productTypeId.toString())) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_TYPE_NOT_FOUND));
        }
        return productTypeRepository.findById(productTypeId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_TYPE_NOT_FOUND)));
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
