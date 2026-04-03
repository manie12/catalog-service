package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.Product.ProductCreateRequest;
import io.catalog.catalog.dto.pojo.Product.ProductResponse;
import io.catalog.catalog.dto.pojo.Product.ProductUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductEntity;
import io.catalog.catalog.repository.ProductRepository;
import io.catalog.catalog.service.ProductService;
import io.catalog.catalog.util.CatalogValidator;
import io.catalog.catalog.util.ProductValidators;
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
public class ProductServiceImpl implements ProductService {

    private final CatalogValidator catalogValidator;
    private final SharedUtils sharedUtils;
    private final ProductRepository productRepository;
    private final ReactiveTx reactiveTx;
    private final ProductValidators productValidators;
    private final DatabaseClient db;

    public ProductServiceImpl(CatalogValidator catalogValidator,
                              SharedUtils sharedUtils,
                              ProductRepository productRepository,
                              ReactiveTx reactiveTx,
                              ProductValidators productValidators,
                              DatabaseClient db) {
        this.catalogValidator = catalogValidator;
        this.sharedUtils = sharedUtils;
        this.productRepository = productRepository;
        this.reactiveTx = reactiveTx;
        this.productValidators = productValidators;
        this.db = db;
    }

    @Override
    public Mono<ProductResponse> createProduct(String requestId, ProductCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = defaultStatus(request.getStatus());

        return productValidators.ensureUniqueCode(normalizedCode, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertProduct(request, normalizedCode, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createProduct] Start requestId={} code={} name={}",
                        requestId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[createProduct] Success requestId={} productId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[createProduct] Failed requestId={} code={} error={}",
                        requestId, normalizedCode, ex.getMessage(), ex));
    }

    private Mono<ProductEntity> insertProduct(ProductCreateRequest r, String code,
                                              RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO products
                    (code, name, product_type_id, parent_product_id, status,
                     is_active, is_sellable, is_bundle, is_variant_only,
                     effective_from, effective_to, owner_domain, fulfillment_mode,
                     version_no, created_at, updated_at)
                VALUES
                    (:code, :name, :productTypeId, :parentProductId,
                     CAST(:status AS record_status),
                     :isActive, :isSellable, :isBundle, :isVariantOnly,
                     :effectiveFrom, :effectiveTo, :ownerDomain, :fulfillmentMode,
                     :versionNo, :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("productTypeId", r.getProductTypeId())
                .bind("parentProductId", r.getParentProductId() != null
                        ? r.getParentProductId() : io.r2dbc.spi.Parameters.inOut(io.r2dbc.spi.R2dbcType.VARCHAR))
                .bind("status", status.name())
                .bind("isActive", sharedUtils.defaultBoolean(r.getIsActive(), true))
                .bind("isSellable", sharedUtils.defaultBoolean(r.getIsSellable(), true))
                .bind("isBundle", sharedUtils.defaultBoolean(r.getIsBundle(), false))
                .bind("isVariantOnly", sharedUtils.defaultBoolean(r.getIsVariantOnly(), false))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : io.r2dbc.spi.Parameters.inOut(io.r2dbc.spi.R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : io.r2dbc.spi.Parameters.inOut(io.r2dbc.spi.R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("ownerDomain", nvl(sharedUtils.normalizeText(r.getOwnerDomain())))
                .bind("fulfillmentMode", nvl(sharedUtils.normalizeText(r.getFulfillmentMode())))
                .bind("versionNo", r.getVersionNo() != null ? r.getVersionNo() : 1)
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductResponse> updateProduct(String requestId, UUID productId, ProductUpdateRequest request) {
        if (sharedUtils.isNullOrEmptyOrBlank(productId.toString())) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());

        return productValidators.loadProduct(productId)
                .flatMap(existing -> productValidators.ensureUniqueCode(normalizedCode, productId)
                        .then(Mono.defer(() -> reactiveTx.required(() ->
                                updateProduct(existing, request, normalizedCode))))
                )
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateProduct] Start requestId={} productId={} code={} name={}",
                        requestId, productId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[updateProduct] Success requestId={} productId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[updateProduct] Failed requestId={} productId={} error={}",
                        requestId, productId, ex.getMessage(), ex));
    }

    private Mono<ProductEntity> updateProduct(ProductEntity existing, ProductUpdateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();

        return db.sql("""
                UPDATE products
                SET code             = :code,
                    name             = :name,
                    product_type_id  = :productTypeId,
                    parent_product_id= :parentProductId,
                    status           = CAST(:status AS record_status),
                    is_active        = :isActive,
                    is_sellable      = :isSellable,
                    is_bundle        = :isBundle,
                    is_variant_only  = :isVariantOnly,
                    effective_from   = :effectiveFrom,
                    effective_to     = :effectiveTo,
                    owner_domain     = :ownerDomain,
                    fulfillment_mode = :fulfillmentMode,
                    version_no       = :versionNo,
                    updated_at       = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", nvl(sharedUtils.normalizeText(r.getName()), existing.getName()))
                .bind("productTypeId", r.getProductTypeId() != null ? r.getProductTypeId() : existing.getProductTypeId())
                .bind("parentProductId", r.getParentProductId() != null
                        ? r.getParentProductId() : io.r2dbc.spi.Parameters.inOut(io.r2dbc.spi.R2dbcType.VARCHAR))
                .bind("status", status.name())
                .bind("isActive", sharedUtils.defaultBoolean(r.getIsActive(), existing.getIsActive()))
                .bind("isSellable", sharedUtils.defaultBoolean(r.getIsSellable(), existing.getIsSellable()))
                .bind("isBundle", sharedUtils.defaultBoolean(r.getIsBundle(), existing.getIsBundle()))
                .bind("isVariantOnly", sharedUtils.defaultBoolean(r.getIsVariantOnly(), existing.getIsVariantOnly()))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : io.r2dbc.spi.Parameters.inOut(io.r2dbc.spi.R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : io.r2dbc.spi.Parameters.inOut(io.r2dbc.spi.R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("ownerDomain", nvl(sharedUtils.normalizeText(r.getOwnerDomain())))
                .bind("fulfillmentMode", nvl(sharedUtils.normalizeText(r.getFulfillmentMode())))
                .bind("versionNo", r.getVersionNo() != null ? r.getVersionNo() : existing.getVersionNo())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductResponse> getProduct(String requestId, UUID productId) {
        return productValidators.loadProduct(productId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getProduct] Start requestId={} productId={}", requestId, productId))
                .doOnSuccess(resp -> log.info("[getProduct] Success requestId={} productId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[getProduct] Failed requestId={} productId={} error={}",
                        requestId, productId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private ProductEntity mapRow(Row row) {
        return ProductEntity.builder()
                .id(row.get("id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .productTypeId(row.get("product_type_id", UUID.class))
                .parentProductId(row.get("parent_product_id", UUID.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .isActive(row.get("is_active", Boolean.class))
                .isSellable(row.get("is_sellable", Boolean.class))
                .isBundle(row.get("is_bundle", Boolean.class))
                .isVariantOnly(row.get("is_variant_only", Boolean.class))
                .effectiveFrom(row.get("effective_from", OffsetDateTime.class))
                .effectiveTo(row.get("effective_to", OffsetDateTime.class))
                .ownerDomain(row.get("owner_domain", String.class))
                .fulfillmentMode(row.get("fulfillment_mode", String.class))
                .versionNo(row.get("version_no", Integer.class))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private ProductResponse toResponse(ProductEntity entity) {
        if (entity == null) return null;
        return ProductResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .productTypeId(entity.getProductTypeId())
                .parentProductId(entity.getParentProductId())
                .status(entity.getStatus())
                .isActive(entity.getIsActive())
                .isSellable(entity.getIsSellable())
                .isBundle(entity.getIsBundle())
                .isVariantOnly(entity.getIsVariantOnly())
                .effectiveFrom(entity.getEffectiveFrom())
                .effectiveTo(entity.getEffectiveTo())
                .ownerDomain(entity.getOwnerDomain())
                .fulfillmentMode(entity.getFulfillmentMode())
                .versionNo(entity.getVersionNo())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    private RecordStatus defaultStatus(RecordStatus status) {
        return status != null ? status : RecordStatus.DRAFT;
    }

    private String nvl(String value) {
        return value != null ? value : "";
    }

    private String nvl(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
