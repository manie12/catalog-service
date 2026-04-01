package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.dto.pojo.BundleItem.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.BundleItemEntity;
import io.catalog.catalog.repository.BundleItemRepository;
import io.catalog.catalog.service.BundleItemService;
import io.catalog.catalog.util.BundleItemValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class BundleItemServiceImpl implements BundleItemService {
    private final SharedUtils sharedUtils;
    private final BundleItemRepository repository;
    private final ReactiveTx reactiveTx;
    private final BundleItemValidator validator;

    public BundleItemServiceImpl(SharedUtils sharedUtils, BundleItemRepository repository, ReactiveTx reactiveTx, BundleItemValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<BundleItemResponse> createItem(String requestId, BundleItemCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ITEM_REQUEST_REQUIRED));
        return validator.validateBundle(request.getBundleId())
                .then(validator.ensureUniqueItem(request.getBundleId(), request.getChildProductId(), null))
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createItem] requestId={} bundleId={}", requestId, request.getBundleId()))
                .doOnSuccess(r -> log.info("[createItem] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createItem] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<BundleItemResponse> updateItem(String requestId, UUID id, BundleItemUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ITEM_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateItem] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateItem] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<BundleItemResponse> getItem(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getItem] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getItem] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private BundleItemEntity toNew(BundleItemCreateRequest r) {
        return BundleItemEntity.builder().bundleId(r.getBundleId()).childProductId(r.getChildProductId())
                .childVariantId(r.getChildVariantId()).itemMode(r.getItemMode()).quantity(r.getQuantity())
                .sortOrder(r.getSortOrder() != null ? r.getSortOrder() : 0)
                .isPriceIncluded(sharedUtils.defaultBoolean(r.getIsPriceIncluded(), false))
                .createdAt(OffsetDateTime.now(ZoneOffset.UTC)).build();
    }

    private BundleItemEntity applyUpdates(BundleItemEntity e, BundleItemUpdateRequest r) {
        if (r.getItemMode() != null) e.setItemMode(r.getItemMode());
        if (r.getQuantity() != null) e.setQuantity(r.getQuantity());
        if (r.getSortOrder() != null) e.setSortOrder(r.getSortOrder());
        if (r.getIsPriceIncluded() != null) e.setIsPriceIncluded(r.getIsPriceIncluded());
        return e;
    }

    private BundleItemResponse toResponse(BundleItemEntity e) {
        return BundleItemResponse.builder().id(e.getId()).bundleId(e.getBundleId()).childProductId(e.getChildProductId())
                .childVariantId(e.getChildVariantId()).itemMode(e.getItemMode()).quantity(e.getQuantity())
                .sortOrder(e.getSortOrder()).isPriceIncluded(e.getIsPriceIncluded()).createdAt(e.getCreatedAt()).build();
    }
}
