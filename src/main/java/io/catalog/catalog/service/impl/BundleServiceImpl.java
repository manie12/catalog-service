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
import io.r2dbc.spi.Row;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
public class BundleServiceImpl implements BundleService {

    private final SharedUtils sharedUtils;
    private final BundleRepository repository;
    private final ReactiveTx reactiveTx;
    private final BundleValidator validator;
    private final DatabaseClient db;

    public BundleServiceImpl(SharedUtils sharedUtils, BundleRepository repository,
                             ReactiveTx reactiveTx, BundleValidator validator,
                             DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<BundleResponse> createBundle(String requestId, BundleCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_REQUEST_REQUIRED));
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return validator.ensureUniqueBundle(request.getBundleProductId(), null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertBundle(request, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createBundle] requestId={} productId={}", requestId, request.getBundleProductId()))
                .doOnSuccess(r -> log.info("[createBundle] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createBundle] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<BundleEntity> insertBundle(BundleCreateRequest r, RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO bundles
                    (bundle_product_id, pricing_strategy, fulfillment_strategy,
                     status, created_at, updated_at)
                VALUES
                    (:bundleProductId, :pricingStrategy, :fulfillmentStrategy,
                     CAST(:status AS record_status), :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("bundleProductId", r.getBundleProductId())
                .bind("pricingStrategy", nvl(r.getPricingStrategy(), "BUNDLE_PRICE"))
                .bind("fulfillmentStrategy", nvl(r.getFulfillmentStrategy(), "EXPLODE_TO_COMPONENTS"))
                .bind("status", status.name())
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<BundleResponse> updateBundle(String requestId, UUID id, BundleUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updateBundle(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateBundle] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateBundle] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<BundleEntity> updateBundle(BundleEntity existing, BundleUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();
        String pricingStrategy = r.getPricingStrategy() != null ? r.getPricingStrategy() : existing.getPricingStrategy();
        String fulfillmentStrategy = r.getFulfillmentStrategy() != null ? r.getFulfillmentStrategy() : existing.getFulfillmentStrategy();

        return db.sql("""
                UPDATE bundles
                SET pricing_strategy      = :pricingStrategy,
                    fulfillment_strategy  = :fulfillmentStrategy,
                    status                = CAST(:status AS record_status),
                    updated_at            = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("pricingStrategy", pricingStrategy)
                .bind("fulfillmentStrategy", fulfillmentStrategy)
                .bind("status", status.name())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<BundleResponse> getBundle(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getBundle] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getBundle] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private BundleEntity mapRow(Row row) {
        return BundleEntity.builder()
                .id(row.get("id", UUID.class))
                .bundleProductId(row.get("bundle_product_id", UUID.class))
                .pricingStrategy(row.get("pricing_strategy", String.class))
                .fulfillmentStrategy(row.get("fulfillment_strategy", String.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private BundleResponse toResponse(BundleEntity e) {
        return BundleResponse.builder()
                .id(e.getId()).bundleProductId(e.getBundleProductId())
                .pricingStrategy(e.getPricingStrategy()).fulfillmentStrategy(e.getFulfillmentStrategy())
                .status(e.getStatus()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt())
                .build();
    }

    private String nvl(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
