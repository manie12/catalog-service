package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantCreateRequest;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantResponse;
import io.catalog.catalog.dto.pojo.ProductVariant.ProductVariantUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductVariantEntity;
import io.catalog.catalog.repository.ProductVariantRepository;
import io.catalog.catalog.service.ProductVariantService;
import io.catalog.catalog.util.ProductValidators;
import io.catalog.catalog.util.ProductVariantValidator;
import io.catalog.catalog.util.SharedUtils;
import io.r2dbc.spi.Parameters;
import io.r2dbc.spi.R2dbcType;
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
public class ProductVariantImpl implements ProductVariantService {

    private final SharedUtils sharedUtils;
    private final ProductVariantRepository productVariantRepository;
    private final ReactiveTx reactiveTx;
    private final ProductVariantValidator productVariantValidator;
    private final ProductValidators productValidators;
    private final DatabaseClient db;

    public ProductVariantImpl(SharedUtils sharedUtils,
                              ProductVariantRepository productVariantRepository,
                              ReactiveTx reactiveTx,
                              ProductVariantValidator productVariantValidator,
                              ProductValidators productValidators,
                              DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.productVariantRepository = productVariantRepository;
        this.reactiveTx = reactiveTx;
        this.productVariantValidator = productVariantValidator;
        this.productValidators = productValidators;
        this.db = db;
    }

    @Override
    public Mono<ProductVariantResponse> createVariant(String requestId, UUID productId, ProductVariantCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_REQUEST_INVALID));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return productValidators.loadProduct(productId)
                .then(productVariantValidator.ensureUniqueCode(normalizedCode, null))
                .then(Mono.defer(() -> reactiveTx.required(() ->
                        insertVariant(request, productId, normalizedCode, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createVariant] Start requestId={} productId={} code={}",
                        requestId, productId, normalizedCode))
                .doOnSuccess(resp -> log.info("[createVariant] Success requestId={} variantId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[createVariant] Failed requestId={} productId={} code={} error={}",
                        requestId, productId, normalizedCode, ex.getMessage(), ex));
    }

    private Mono<ProductVariantEntity> insertVariant(ProductVariantCreateRequest r, UUID productId,
                                                     String code, RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO product_variants
                    (product_id, code, name, sku, sort_order, status,
                     is_default, is_active, effective_from, effective_to,
                     version_no, created_at, updated_at)
                VALUES
                    (:productId, :code, :name, :sku, :sortOrder,
                     CAST(:status AS record_status),
                     :isDefault, :isActive, :effectiveFrom, :effectiveTo,
                     :versionNo, :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("productId", productId)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("sku", nvl(sharedUtils.normalizeText(r.getSku())))
                .bind("sortOrder", r.getSortOrder() != null ? r.getSortOrder() : 0)
                .bind("status", status.name())
                .bind("isDefault", sharedUtils.defaultBoolean(r.getIsDefault(), false))
                .bind("isActive", sharedUtils.defaultBoolean(r.getIsActive(), true))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("versionNo", r.getVersionNo() != null ? r.getVersionNo() : 1)
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductVariantResponse> updateVariant(String requestId, UUID productId, UUID variantId,
                                                      ProductVariantUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_REQUEST_INVALID));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());

        return productValidators.loadProduct(productId)
                .then(productVariantValidator.loadVariantByProduct(variantId, productId))
                .flatMap(existing -> productVariantValidator.ensureUniqueCode(normalizedCode, variantId)
                        .then(Mono.defer(() -> reactiveTx.required(() ->
                                updateVariant(existing, request, normalizedCode))))
                )
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateVariant] Start requestId={} productId={} variantId={} code={}",
                        requestId, productId, variantId, normalizedCode))
                .doOnSuccess(resp -> log.info("[updateVariant] Success requestId={} variantId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[updateVariant] Failed requestId={} productId={} variantId={} error={}",
                        requestId, productId, variantId, ex.getMessage(), ex));
    }

    private Mono<ProductVariantEntity> updateVariant(ProductVariantEntity existing,
                                                     ProductVariantUpdateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();

        return db.sql("""
                UPDATE product_variants
                SET code           = :code,
                    name           = :name,
                    sku            = :sku,
                    sort_order     = :sortOrder,
                    status         = CAST(:status AS record_status),
                    is_default     = :isDefault,
                    is_active      = :isActive,
                    effective_from = :effectiveFrom,
                    effective_to   = :effectiveTo,
                    version_no     = :versionNo,
                    updated_at     = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", nvl(sharedUtils.normalizeText(r.getName()), existing.getName()))
                .bind("sku", nvl(sharedUtils.normalizeText(r.getSku())))
                .bind("sortOrder", r.getSortOrder() != null ? r.getSortOrder() : existing.getSortOrder())
                .bind("status", status.name())
                .bind("isDefault", sharedUtils.defaultBoolean(r.getIsDefault(), existing.getIsDefault()))
                .bind("isActive", sharedUtils.defaultBoolean(r.getIsActive(), existing.getIsActive()))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("versionNo", r.getVersionNo() != null ? r.getVersionNo() : existing.getVersionNo())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductVariantResponse> getVariant(String requestId, UUID productId, UUID variantId) {
        return productValidators.loadProduct(productId)
                .then(productVariantValidator.loadVariantByProduct(variantId, productId))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getVariant] Start requestId={} productId={} variantId={}",
                        requestId, productId, variantId))
                .doOnSuccess(resp -> log.info("[getVariant] Success requestId={} variantId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[getVariant] Failed requestId={} productId={} variantId={} error={}",
                        requestId, productId, variantId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private ProductVariantEntity mapRow(Row row) {
        return ProductVariantEntity.builder()
                .id(row.get("id", UUID.class))
                .productId(row.get("product_id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .sku(row.get("sku", String.class))
                .sortOrder(row.get("sort_order", Integer.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .isDefault(row.get("is_default", Boolean.class))
                .isActive(row.get("is_active", Boolean.class))
                .effectiveFrom(row.get("effective_from", OffsetDateTime.class))
                .effectiveTo(row.get("effective_to", OffsetDateTime.class))
                .versionNo(row.get("version_no", Integer.class))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private ProductVariantResponse toResponse(ProductVariantEntity entity) {
        return ProductVariantResponse.builder()
                .id(entity.getId())
                .productId(entity.getProductId())
                .code(entity.getCode())
                .name(entity.getName())
                .sku(entity.getSku())
                .sortOrder(entity.getSortOrder())
                .status(entity.getStatus())
                .isDefault(entity.getIsDefault())
                .isActive(entity.getIsActive())
                .effectiveFrom(entity.getEffectiveFrom())
                .effectiveTo(entity.getEffectiveTo())
                .versionNo(entity.getVersionNo())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private String nvl(String value) {
        return value != null ? value : "";
    }

    private String nvl(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
