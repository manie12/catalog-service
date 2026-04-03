package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeCreateRequest;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeResponse;
import io.catalog.catalog.dto.pojo.ProductType.ProductTypeUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductTypeEntity;
import io.catalog.catalog.repository.ProductTypeRepository;
import io.catalog.catalog.service.ProductTypeService;
import io.catalog.catalog.util.ProductTypeValidator;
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
public class ProductTypeServiceImpl implements ProductTypeService {

    private final SharedUtils sharedUtils;
    private final ProductTypeRepository productTypeRepository;
    private final ReactiveTx reactiveTx;
    private final ProductTypeValidator productTypeValidator;
    private final DatabaseClient db;

    public ProductTypeServiceImpl(SharedUtils sharedUtils,
                                  ProductTypeRepository productTypeRepository,
                                  ReactiveTx reactiveTx,
                                  ProductTypeValidator productTypeValidator,
                                  DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.productTypeRepository = productTypeRepository;
        this.reactiveTx = reactiveTx;
        this.productTypeValidator = productTypeValidator;
        this.db = db;
    }

    @Override
    public Mono<ProductTypeResponse> createProductType(String requestId, ProductTypeCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_TYPE_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return productTypeValidator.ensureUniqueCode(normalizedCode, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertProductType(request, normalizedCode, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createProductType] Start requestId={} code={} name={}",
                        requestId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[createProductType] Success requestId={} productTypeId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[createProductType] Failed requestId={} code={} error={}",
                        requestId, normalizedCode, ex.getMessage(), ex));
    }

    private Mono<ProductTypeEntity> insertProductType(ProductTypeCreateRequest r,
                                                      String code, RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO product_types
                    (code, name, description, requires_variant, supports_bundles,
                     supports_pricing, supports_tax, supports_content, status, created_at, updated_at)
                VALUES
                    (:code, :name, :description, :requiresVariant, :supportsBundles,
                     :supportsPricing, :supportsTax, :supportsContent,
                     CAST(:status AS record_status), :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("requiresVariant", sharedUtils.defaultBoolean(r.getRequiresVariant(), false))
                .bind("supportsBundles", sharedUtils.defaultBoolean(r.getSupportsBundles(), false))
                .bind("supportsPricing", sharedUtils.defaultBoolean(r.getSupportsPricing(), false))
                .bind("supportsTax", sharedUtils.defaultBoolean(r.getSupportsTax(), false))
                .bind("supportsContent", sharedUtils.defaultBoolean(r.getSupportsContent(), false))
                .bind("status", status.name())
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductTypeResponse> updateProductType(String requestId, UUID productTypeId, ProductTypeUpdateRequest request) {
        if (productTypeId == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.PRODUCT_TYPE_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());

        return productTypeValidator.loadProductType(productTypeId)
                .flatMap(existing -> productTypeValidator.ensureUniqueCode(normalizedCode, productTypeId)
                        .then(Mono.defer(() -> reactiveTx.required(() ->
                                updateProductType(existing, request, normalizedCode))))
                )
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateProductType] Start requestId={} productTypeId={} code={} name={}",
                        requestId, productTypeId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[updateProductType] Success requestId={} productTypeId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[updateProductType] Failed requestId={} productTypeId={} error={}",
                        requestId, productTypeId, ex.getMessage(), ex));
    }

    private Mono<ProductTypeEntity> updateProductType(ProductTypeEntity existing,
                                                      ProductTypeUpdateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();

        return db.sql("""
                UPDATE product_types
                SET code              = :code,
                    name              = :name,
                    description       = :description,
                    requires_variant  = :requiresVariant,
                    supports_bundles  = :supportsBundles,
                    supports_pricing  = :supportsPricing,
                    supports_tax      = :supportsTax,
                    supports_content  = :supportsContent,
                    status            = CAST(:status AS record_status),
                    updated_at        = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", nvl(sharedUtils.normalizeText(r.getName()), existing.getName()))
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("requiresVariant", sharedUtils.defaultBoolean(r.getRequiresVariant(), existing.getRequiresVariant()))
                .bind("supportsBundles", sharedUtils.defaultBoolean(r.getSupportsBundles(), existing.getSupportsBundles()))
                .bind("supportsPricing", sharedUtils.defaultBoolean(r.getSupportsPricing(), existing.getSupportsPricing()))
                .bind("supportsTax", sharedUtils.defaultBoolean(r.getSupportsTax(), existing.getSupportsTax()))
                .bind("supportsContent", sharedUtils.defaultBoolean(r.getSupportsContent(), existing.getSupportsContent()))
                .bind("status", status.name())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductTypeResponse> getProductType(String requestId, UUID productTypeId) {
        return productTypeValidator.loadProductType(productTypeId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getProductType] Start requestId={} productTypeId={}",
                        requestId, productTypeId))
                .doOnSuccess(resp -> log.info("[getProductType] Success requestId={} productTypeId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[getProductType] Failed requestId={} productTypeId={} error={}",
                        requestId, productTypeId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private ProductTypeEntity mapRow(Row row) {
        return ProductTypeEntity.builder()
                .id(row.get("id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .description(row.get("description", String.class))
                .requiresVariant(row.get("requires_variant", Boolean.class))
                .supportsBundles(row.get("supports_bundles", Boolean.class))
                .supportsPricing(row.get("supports_pricing", Boolean.class))
                .supportsTax(row.get("supports_tax", Boolean.class))
                .supportsContent(row.get("supports_content", Boolean.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private ProductTypeResponse toResponse(ProductTypeEntity entity) {
        return ProductTypeResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .requiresVariant(entity.getRequiresVariant())
                .supportsBundles(entity.getSupportsBundles())
                .supportsPricing(entity.getSupportsPricing())
                .supportsTax(entity.getSupportsTax())
                .supportsContent(entity.getSupportsContent())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    /** Returns value if non-null, otherwise empty string (for nullable TEXT columns). */
    private String nvl(String value) {
        return value != null ? value : "";
    }

    /** Returns value if non-null, otherwise fallback. */
    private String nvl(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
