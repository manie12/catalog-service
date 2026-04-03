package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.AttributeDataType;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionCreateRequest;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionResponse;
import io.catalog.catalog.dto.pojo.ProductAttributeDefinition.ProductAttributeDefinitionUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductAttributeDefinitionEntity;
import io.catalog.catalog.repository.ProductAttributeDefinitionRepository;
import io.catalog.catalog.service.ProductAttributeDefinitionService;
import io.catalog.catalog.util.ProductAttributeDefinitionValidator;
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
public class ProductAttributeDefinitionServiceImpl implements ProductAttributeDefinitionService {

    private final SharedUtils sharedUtils;
    private final ProductAttributeDefinitionRepository attributeDefinitionRepository;
    private final ReactiveTx reactiveTx;
    private final ProductAttributeDefinitionValidator attributeDefinitionValidator;
    private final DatabaseClient db;

    public ProductAttributeDefinitionServiceImpl(SharedUtils sharedUtils,
                                                 ProductAttributeDefinitionRepository attributeDefinitionRepository,
                                                 ReactiveTx reactiveTx,
                                                 ProductAttributeDefinitionValidator attributeDefinitionValidator,
                                                 DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.attributeDefinitionRepository = attributeDefinitionRepository;
        this.reactiveTx = reactiveTx;
        this.attributeDefinitionValidator = attributeDefinitionValidator;
        this.db = db;
    }

    @Override
    public Mono<ProductAttributeDefinitionResponse> createAttributeDefinition(String requestId,
                                                                               ProductAttributeDefinitionCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_DEFINITION_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return attributeDefinitionValidator.ensureUniqueCode(normalizedCode, null)
                .then(Mono.defer(() -> reactiveTx.required(() ->
                        insertAttributeDefinition(request, normalizedCode, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createAttributeDefinition] Start requestId={} code={} name={}",
                        requestId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[createAttributeDefinition] Success requestId={} attributeDefinitionId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[createAttributeDefinition] Failed requestId={} code={} error={}",
                        requestId, normalizedCode, ex.getMessage(), ex));
    }

    private Mono<ProductAttributeDefinitionEntity> insertAttributeDefinition(
            ProductAttributeDefinitionCreateRequest r, String code,
            RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO product_attribute_definitions
                    (code, name, description,
                     data_type, applies_to,
                     is_required, is_filterable, is_searchable,
                     status, created_at, updated_at)
                VALUES
                    (:code, :name, :description,
                     CAST(:dataType AS attribute_data_type_enum),
                     CAST(:appliesTo AS product_scope_type),
                     :isRequired, :isFilterable, :isSearchable,
                     CAST(:status AS record_status), :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("dataType", r.getDataType().name())
                .bind("appliesTo", r.getAppliesTo().name())
                .bind("isRequired", sharedUtils.defaultBoolean(r.getIsRequired(), false))
                .bind("isFilterable", sharedUtils.defaultBoolean(r.getIsFilterable(), false))
                .bind("isSearchable", sharedUtils.defaultBoolean(r.getIsSearchable(), false))
                .bind("status", status.name())
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductAttributeDefinitionResponse> updateAttributeDefinition(String requestId,
                                                                               UUID attributeDefinitionId,
                                                                               ProductAttributeDefinitionUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_DEFINITION_REQUEST_REQUIRED));
        }

        String normalizedCode = sharedUtils.normalizeCode(request.getCode());

        return attributeDefinitionValidator.loadAttributeDefinition(attributeDefinitionId)
                .flatMap(existing -> attributeDefinitionValidator.ensureUniqueCode(normalizedCode, attributeDefinitionId)
                        .then(Mono.defer(() -> reactiveTx.required(() ->
                                updateAttributeDefinition(existing, request, normalizedCode))))
                )
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateAttributeDefinition] Start requestId={} attributeDefinitionId={} code={} name={}",
                        requestId, attributeDefinitionId, normalizedCode, sharedUtils.normalizeText(request.getName())))
                .doOnSuccess(resp -> log.info("[updateAttributeDefinition] Success requestId={} attributeDefinitionId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[updateAttributeDefinition] Failed requestId={} attributeDefinitionId={} error={}",
                        requestId, attributeDefinitionId, ex.getMessage(), ex));
    }

    private Mono<ProductAttributeDefinitionEntity> updateAttributeDefinition(
            ProductAttributeDefinitionEntity existing,
            ProductAttributeDefinitionUpdateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();
        AttributeDataType dataType = r.getDataType() != null ? r.getDataType() : existing.getDataType();
        ProductScopeType appliesTo = r.getAppliesTo() != null ? r.getAppliesTo() : existing.getAppliesTo();

        return db.sql("""
                UPDATE product_attribute_definitions
                SET code          = :code,
                    name          = :name,
                    description   = :description,
                    data_type     = CAST(:dataType AS attribute_data_type_enum),
                    applies_to    = CAST(:appliesTo AS product_scope_type),
                    is_required   = :isRequired,
                    is_filterable = :isFilterable,
                    is_searchable = :isSearchable,
                    status        = CAST(:status AS record_status),
                    updated_at    = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", nvl(sharedUtils.normalizeText(r.getName()), existing.getName()))
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("dataType", dataType.name())
                .bind("appliesTo", appliesTo.name())
                .bind("isRequired", sharedUtils.defaultBoolean(r.getIsRequired(), existing.getIsRequired()))
                .bind("isFilterable", sharedUtils.defaultBoolean(r.getIsFilterable(), existing.getIsFilterable()))
                .bind("isSearchable", sharedUtils.defaultBoolean(r.getIsSearchable(), existing.getIsSearchable()))
                .bind("status", status.name())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductAttributeDefinitionResponse> getAttributeDefinition(String requestId,
                                                                            UUID attributeDefinitionId) {
        return attributeDefinitionValidator.loadAttributeDefinition(attributeDefinitionId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getAttributeDefinition] Start requestId={} attributeDefinitionId={}",
                        requestId, attributeDefinitionId))
                .doOnSuccess(resp -> log.info("[getAttributeDefinition] Success requestId={} attributeDefinitionId={} code={}",
                        requestId, resp != null ? resp.getId() : null, resp != null ? resp.getCode() : null))
                .doOnError(ex -> log.error("[getAttributeDefinition] Failed requestId={} attributeDefinitionId={} error={}",
                        requestId, attributeDefinitionId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private ProductAttributeDefinitionEntity mapRow(Row row) {
        return ProductAttributeDefinitionEntity.builder()
                .id(row.get("id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .description(row.get("description", String.class))
                .dataType(AttributeDataType.valueOf(row.get("data_type", String.class)))
                .appliesTo(ProductScopeType.valueOf(row.get("applies_to", String.class)))
                .isRequired(row.get("is_required", Boolean.class))
                .isFilterable(row.get("is_filterable", Boolean.class))
                .isSearchable(row.get("is_searchable", Boolean.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private ProductAttributeDefinitionResponse toResponse(ProductAttributeDefinitionEntity entity) {
        return ProductAttributeDefinitionResponse.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .description(entity.getDescription())
                .dataType(entity.getDataType())
                .appliesTo(entity.getAppliesTo())
                .isRequired(entity.getIsRequired())
                .isFilterable(entity.getIsFilterable())
                .isSearchable(entity.getIsSearchable())
                .status(entity.getStatus())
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
