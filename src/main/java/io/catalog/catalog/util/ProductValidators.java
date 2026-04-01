package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductEntity;
import io.catalog.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductValidators {
    private final SharedUtils sharedUtils;
    private final CatalogValidator catalogValidator;
    private final ProductRepository productRepository;


    public Mono<Void> ensureUniqueCode(String normalizedCode, UUID ignoreId) {
        if (this.sharedUtils.isNullOrEmptyOrBlank(normalizedCode)) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_NOT_FOUND));
        }

        return productRepository.findByCode(normalizedCode)
                .flatMap(existing -> {
                    if (ignoreId != null && ignoreId.equals(existing.getId())) {
                        return Mono.empty();
                    }
                    return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_ALREADY_EXIST));
                })
                .then();
    }
    public Mono<ProductEntity> loadProduct(UUID productId) {
        if (this.sharedUtils.isNullOrEmptyOrBlank(productId.toString())) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_NOT_FOUND));
        }
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_NOT_FOUND)));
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
