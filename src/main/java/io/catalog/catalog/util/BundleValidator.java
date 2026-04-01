package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.BundleEntity;
import io.catalog.catalog.repository.BundleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class BundleValidator {
    private final SharedUtils sharedUtils;
    private final BundleRepository repository;

    public Mono<Void> ensureUniqueBundle(UUID bundleProductId, UUID ignoreId) {
        if (bundleProductId == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_PRODUCT_ID_REQUIRED));
        return repository.findByBundleProductId(bundleProductId).flatMap(e -> {
            if (ignoreId != null && ignoreId.equals(e.getId())) return Mono.empty();
            return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ALREADY_EXISTS));
        }).then();
    }

    public Mono<BundleEntity> load(UUID id) {
        if (id == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_NOT_FOUND));
        return repository.findById(id).switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_NOT_FOUND)));
    }

    public String resolveRequestId(String header, String payload) {
        if (!sharedUtils.isNullOrEmptyOrBlank(payload)) return payload;
        if (!sharedUtils.isNullOrEmptyOrBlank(header)) return header;
        return UUID.randomUUID().toString();
    }
}
