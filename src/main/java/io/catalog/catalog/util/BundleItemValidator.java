package io.catalog.catalog.util;

import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.BundleItemEntity;
import io.catalog.catalog.repository.BundleItemRepository;
import io.catalog.catalog.repository.BundleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Slf4j @Service @RequiredArgsConstructor
public class BundleItemValidator {
    private final SharedUtils sharedUtils;
    private final BundleItemRepository repository;
    private final BundleRepository bundleRepository;

    public Mono<Void> validateBundle(UUID bundleId) {
        if (bundleId == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ITEM_BUNDLE_ID_REQUIRED));
        return bundleRepository.findById(bundleId)
                .switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_NOT_FOUND))).then();
    }

    public Mono<Void> ensureUniqueItem(UUID bundleId, UUID childProductId, UUID ignoreId) {
        return repository.findByBundleIdAndChildProductId(bundleId, childProductId).flatMap(e -> {
            if (ignoreId != null && ignoreId.equals(e.getId())) return Mono.empty();
            return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ITEM_ALREADY_EXISTS));
        }).then();
    }

    public Mono<BundleItemEntity> load(UUID id) {
        if (id == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ITEM_NOT_FOUND));
        return repository.findById(id).switchIfEmpty(Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ITEM_NOT_FOUND)));
    }

    public Mono<BundleItemEntity> loadByBundle(UUID itemId, UUID bundleId) {
        return load(itemId).flatMap(e -> {
            if (!bundleId.equals(e.getBundleId())) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ITEM_MISMATCH));
            return Mono.just(e);
        });
    }

    public String resolveRequestId(String header, String payload) {
        if (!sharedUtils.isNullOrEmptyOrBlank(payload)) return payload;
        if (!sharedUtils.isNullOrEmptyOrBlank(header)) return header;
        return UUID.randomUUID().toString();
    }
}
