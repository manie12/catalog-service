package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.Bundle.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.BundleEntity;
import io.catalog.catalog.repository.BundleRepository;
import io.catalog.catalog.service.BundleService;
import io.catalog.catalog.util.BundleValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class BundleServiceImpl implements BundleService {
    private final SharedUtils sharedUtils;
    private final BundleRepository repository;
    private final ReactiveTx reactiveTx;
    private final BundleValidator validator;

    public BundleServiceImpl(SharedUtils sharedUtils, BundleRepository repository, ReactiveTx reactiveTx, BundleValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<BundleResponse> createBundle(String requestId, BundleCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_REQUEST_REQUIRED));
        return validator.ensureUniqueBundle(request.getBundleProductId(), null)
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createBundle] requestId={} productId={}", requestId, request.getBundleProductId()))
                .doOnSuccess(r -> log.info("[createBundle] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createBundle] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<BundleResponse> updateBundle(String requestId, UUID id, BundleUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateBundle] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateBundle] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<BundleResponse> getBundle(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getBundle] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getBundle] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private BundleEntity toNew(BundleCreateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return BundleEntity.builder().bundleProductId(r.getBundleProductId())
                .pricingStrategy(r.getPricingStrategy()).fulfillmentStrategy(r.getFulfillmentStrategy())
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE).createdAt(now).updatedAt(now).build();
    }

    private BundleEntity applyUpdates(BundleEntity e, BundleUpdateRequest r) {
        e.setPricingStrategy(r.getPricingStrategy()); e.setFulfillmentStrategy(r.getFulfillmentStrategy());
        if (r.getStatus() != null) e.setStatus(r.getStatus()); e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private BundleResponse toResponse(BundleEntity e) {
        return BundleResponse.builder().id(e.getId()).bundleProductId(e.getBundleProductId())
                .pricingStrategy(e.getPricingStrategy()).fulfillmentStrategy(e.getFulfillmentStrategy())
                .status(e.getStatus()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
