package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.BundleItemMode;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.dto.pojo.BundleItem.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.BundleItemEntity;
import io.catalog.catalog.repository.BundleItemRepository;
import io.catalog.catalog.service.BundleItemService;
import io.catalog.catalog.util.BundleItemValidator;
import io.catalog.catalog.util.SharedUtils;
import io.r2dbc.spi.Parameters;
import io.r2dbc.spi.R2dbcType;
import io.r2dbc.spi.Row;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
public class BundleItemServiceImpl implements BundleItemService {

    private final SharedUtils sharedUtils;
    private final BundleItemRepository repository;
    private final ReactiveTx reactiveTx;
    private final BundleItemValidator validator;
    private final DatabaseClient db;

    public BundleItemServiceImpl(SharedUtils sharedUtils,
                                 BundleItemRepository repository,
                                 ReactiveTx reactiveTx,
                                 BundleItemValidator validator,
                                 DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<BundleItemResponse> createItem(String requestId, BundleItemCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ITEM_REQUEST_REQUIRED));
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        return validator.validateBundle(request.getBundleId())
                .then(validator.ensureUniqueItem(request.getBundleId(), request.getChildProductId(), null))
                .then(Mono.defer(() -> reactiveTx.required(() -> insertItem(request, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createItem] requestId={} bundleId={}", requestId, request.getBundleId()))
                .doOnSuccess(r -> log.info("[createItem] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createItem] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<BundleItemEntity> insertItem(BundleItemCreateRequest r, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO bundle_items
                    (bundle_id, child_product_id, child_variant_id,
                     item_mode, quantity, sort_order,
                     is_price_included, created_at)
                VALUES
                    (:bundleId, :childProductId, :childVariantId,
                     CAST(:itemMode AS bundle_item_mode_enum),
                     :quantity, :sortOrder,
                     :isPriceIncluded, :createdAt)
                RETURNING *
                """)
                .bind("bundleId", r.getBundleId())
                .bind("childProductId", r.getChildProductId())
                .bind("childVariantId", r.getChildVariantId() != null
                        ? r.getChildVariantId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("itemMode", r.getItemMode().name())
                .bind("quantity", r.getQuantity() != null ? r.getQuantity() : BigDecimal.ONE)
                .bind("sortOrder", r.getSortOrder() != null ? r.getSortOrder() : 0)
                .bind("isPriceIncluded", sharedUtils.defaultBoolean(r.getIsPriceIncluded(), false))
                .bind("createdAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<BundleItemResponse> updateItem(String requestId, UUID id, BundleItemUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.BUNDLE_ITEM_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updateItem(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateItem] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateItem] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<BundleItemEntity> updateItem(BundleItemEntity existing, BundleItemUpdateRequest r) {
        BundleItemMode itemMode = r.getItemMode() != null ? r.getItemMode() : existing.getItemMode();
        BigDecimal quantity = r.getQuantity() != null ? r.getQuantity() : existing.getQuantity();
        int sortOrder = r.getSortOrder() != null ? r.getSortOrder() : existing.getSortOrder();
        boolean isPriceIncluded = r.getIsPriceIncluded() != null ? r.getIsPriceIncluded() : existing.getIsPriceIncluded();

        return db.sql("""
                UPDATE bundle_items
                SET item_mode        = CAST(:itemMode AS bundle_item_mode_enum),
                    quantity         = :quantity,
                    sort_order       = :sortOrder,
                    is_price_included = :isPriceIncluded
                WHERE id = :id
                RETURNING *
                """)
                .bind("itemMode", itemMode.name())
                .bind("quantity", quantity)
                .bind("sortOrder", sortOrder)
                .bind("isPriceIncluded", isPriceIncluded)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<BundleItemResponse> getItem(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getItem] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getItem] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private BundleItemEntity mapRow(Row row) {
        return BundleItemEntity.builder()
                .id(row.get("id", UUID.class))
                .bundleId(row.get("bundle_id", UUID.class))
                .childProductId(row.get("child_product_id", UUID.class))
                .childVariantId(row.get("child_variant_id", UUID.class))
                .itemMode(BundleItemMode.valueOf(row.get("item_mode", String.class)))
                .quantity(row.get("quantity", BigDecimal.class))
                .sortOrder(row.get("sort_order", Integer.class))
                .isPriceIncluded(row.get("is_price_included", Boolean.class))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .build();
    }

    private BundleItemResponse toResponse(BundleItemEntity e) {
        return BundleItemResponse.builder()
                .id(e.getId()).bundleId(e.getBundleId()).childProductId(e.getChildProductId())
                .childVariantId(e.getChildVariantId()).itemMode(e.getItemMode()).quantity(e.getQuantity())
                .sortOrder(e.getSortOrder()).isPriceIncluded(e.getIsPriceIncluded()).createdAt(e.getCreatedAt())
                .build();
    }
}
