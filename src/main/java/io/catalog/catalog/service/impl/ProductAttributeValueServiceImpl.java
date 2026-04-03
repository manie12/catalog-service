package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.ProductScopeType;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueCreateRequest;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueResponse;
import io.catalog.catalog.dto.pojo.ProductAttributeValue.ProductAttributeValueUpdateRequest;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ProductAttributeValueEntity;
import io.catalog.catalog.repository.ProductAttributeValueRepository;
import io.catalog.catalog.service.ProductAttributeValueService;
import io.catalog.catalog.util.ProductAttributeDefinitionValidator;
import io.catalog.catalog.util.ProductAttributeValueValidator;
import io.catalog.catalog.util.SharedUtils;
import io.r2dbc.spi.Parameters;
import io.r2dbc.spi.R2dbcType;
import io.r2dbc.spi.Row;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
public class ProductAttributeValueServiceImpl implements ProductAttributeValueService {

    private final SharedUtils sharedUtils;
    private final ProductAttributeValueRepository attributeValueRepository;
    private final ReactiveTx reactiveTx;
    private final ProductAttributeValueValidator attributeValueValidator;
    private final ProductAttributeDefinitionValidator attributeDefinitionValidator;
    private final DatabaseClient db;

    public ProductAttributeValueServiceImpl(SharedUtils sharedUtils,
                                            ProductAttributeValueRepository attributeValueRepository,
                                            ReactiveTx reactiveTx,
                                            ProductAttributeValueValidator attributeValueValidator,
                                            ProductAttributeDefinitionValidator attributeDefinitionValidator,
                                            DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.attributeValueRepository = attributeValueRepository;
        this.reactiveTx = reactiveTx;
        this.attributeValueValidator = attributeValueValidator;
        this.attributeDefinitionValidator = attributeDefinitionValidator;
        this.db = db;
    }

    @Override
    public Mono<ProductAttributeValueResponse> createAttributeValue(String requestId,
                                                                     ProductAttributeValueCreateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_REQUEST_REQUIRED));
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        return attributeDefinitionValidator.loadAttributeDefinition(request.getAttributeDefinitionId())
                .then(attributeValueValidator.validateScopeId(request))
                .then(attributeValueValidator.ensureUniqueValue(request, null))
                .then(Mono.defer(() -> reactiveTx.required(() -> insertAttributeValue(request, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createAttributeValue] Start requestId={} definitionId={} scopeType={}",
                        requestId, request.getAttributeDefinitionId(), request.getScopeType()))
                .doOnSuccess(resp -> log.info("[createAttributeValue] Success requestId={} attributeValueId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[createAttributeValue] Failed requestId={} definitionId={} error={}",
                        requestId, request.getAttributeDefinitionId(), ex.getMessage(), ex));
    }

    private Mono<ProductAttributeValueEntity> insertAttributeValue(ProductAttributeValueCreateRequest r,
                                                                    OffsetDateTime now) {
        return db.sql("""
                INSERT INTO product_attribute_values
                    (attribute_definition_id, scope_type,
                     product_id, product_variant_id, offer_id,
                     value_string, value_text, value_integer, value_decimal,
                     value_boolean, value_date, value_timestamp, value_json,
                     effective_from, effective_to, created_at, updated_at)
                VALUES
                    (:attributeDefinitionId, CAST(:scopeType AS product_scope_type),
                     :productId, :productVariantId, :offerId,
                     :valueString, :valueText, :valueInteger, :valueDecimal,
                     :valueBoolean, :valueDate, :valueTimestamp, :valueJson,
                     :effectiveFrom, :effectiveTo, :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("attributeDefinitionId", r.getAttributeDefinitionId())
                .bind("scopeType", r.getScopeType().name())
                .bind("productId", r.getProductId() != null
                        ? r.getProductId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("productVariantId", r.getProductVariantId() != null
                        ? r.getProductVariantId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("offerId", r.getOfferId() != null
                        ? r.getOfferId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("valueString", r.getValueString() != null
                        ? r.getValueString() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("valueText", r.getValueText() != null
                        ? r.getValueText() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("valueInteger", r.getValueInteger() != null
                        ? r.getValueInteger() : Parameters.inOut(R2dbcType.BIGINT))
                .bind("valueDecimal", r.getValueDecimal() != null
                        ? r.getValueDecimal() : Parameters.inOut(R2dbcType.NUMERIC))
                .bind("valueBoolean", r.getValueBoolean() != null
                        ? r.getValueBoolean() : Parameters.inOut(R2dbcType.BOOLEAN))
                .bind("valueDate", r.getValueDate() != null
                        ? r.getValueDate() : Parameters.inOut(R2dbcType.DATE))
                .bind("valueTimestamp", r.getValueTimestamp() != null
                        ? r.getValueTimestamp() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("valueJson", r.getValueJson() != null
                        ? r.getValueJson() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductAttributeValueResponse> updateAttributeValue(String requestId, UUID attributeValueId,
                                                                     ProductAttributeValueUpdateRequest request) {
        if (request == null) {
            return Mono.error(CatalogException.of(CatalogErrorType.ATTRIBUTE_VALUE_REQUEST_REQUIRED));
        }

        return attributeValueValidator.loadAttributeValue(attributeValueId)
                .flatMap(existing -> Mono.defer(() -> reactiveTx.required(() ->
                        updateAttributeValue(existing, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateAttributeValue] Start requestId={} attributeValueId={}",
                        requestId, attributeValueId))
                .doOnSuccess(resp -> log.info("[updateAttributeValue] Success requestId={} attributeValueId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[updateAttributeValue] Failed requestId={} attributeValueId={} error={}",
                        requestId, attributeValueId, ex.getMessage(), ex));
    }

    private Mono<ProductAttributeValueEntity> updateAttributeValue(ProductAttributeValueEntity existing,
                                                                    ProductAttributeValueUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        return db.sql("""
                UPDATE product_attribute_values
                SET value_string    = :valueString,
                    value_text      = :valueText,
                    value_integer   = :valueInteger,
                    value_decimal   = :valueDecimal,
                    value_boolean   = :valueBoolean,
                    value_date      = :valueDate,
                    value_timestamp = :valueTimestamp,
                    value_json      = :valueJson,
                    effective_from  = :effectiveFrom,
                    effective_to    = :effectiveTo,
                    updated_at      = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("valueString", r.getValueString() != null
                        ? r.getValueString() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("valueText", r.getValueText() != null
                        ? r.getValueText() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("valueInteger", r.getValueInteger() != null
                        ? r.getValueInteger() : Parameters.inOut(R2dbcType.BIGINT))
                .bind("valueDecimal", r.getValueDecimal() != null
                        ? r.getValueDecimal() : Parameters.inOut(R2dbcType.NUMERIC))
                .bind("valueBoolean", r.getValueBoolean() != null
                        ? r.getValueBoolean() : Parameters.inOut(R2dbcType.BOOLEAN))
                .bind("valueDate", r.getValueDate() != null
                        ? r.getValueDate() : Parameters.inOut(R2dbcType.DATE))
                .bind("valueTimestamp", r.getValueTimestamp() != null
                        ? r.getValueTimestamp() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("valueJson", r.getValueJson() != null
                        ? r.getValueJson() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<ProductAttributeValueResponse> getAttributeValue(String requestId, UUID attributeValueId) {
        return attributeValueValidator.loadAttributeValue(attributeValueId)
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getAttributeValue] Start requestId={} attributeValueId={}",
                        requestId, attributeValueId))
                .doOnSuccess(resp -> log.info("[getAttributeValue] Success requestId={} attributeValueId={}",
                        requestId, resp != null ? resp.getId() : null))
                .doOnError(ex -> log.error("[getAttributeValue] Failed requestId={} attributeValueId={} error={}",
                        requestId, attributeValueId, ex.getMessage(), ex));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private ProductAttributeValueEntity mapRow(Row row) {
        return ProductAttributeValueEntity.builder()
                .id(row.get("id", UUID.class))
                .attributeDefinitionId(row.get("attribute_definition_id", UUID.class))
                .scopeType(ProductScopeType.valueOf(row.get("scope_type", String.class)))
                .productId(row.get("product_id", UUID.class))
                .productVariantId(row.get("product_variant_id", UUID.class))
                .offerId(row.get("offer_id", UUID.class))
                .valueString(row.get("value_string", String.class))
                .valueText(row.get("value_text", String.class))
                .valueInteger(row.get("value_integer", Long.class))
                .valueDecimal(row.get("value_decimal", BigDecimal.class))
                .valueBoolean(row.get("value_boolean", Boolean.class))
                .valueDate(row.get("value_date", LocalDate.class))
                .valueTimestamp(row.get("value_timestamp", OffsetDateTime.class))
                .valueJson(row.get("value_json", String.class))
                .effectiveFrom(row.get("effective_from", OffsetDateTime.class))
                .effectiveTo(row.get("effective_to", OffsetDateTime.class))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }


    private ProductAttributeValueResponse toResponse(ProductAttributeValueEntity entity) {
        return ProductAttributeValueResponse.builder()
                .id(entity.getId())
                .attributeDefinitionId(entity.getAttributeDefinitionId())
                .scopeType(entity.getScopeType())
                .productId(entity.getProductId())
                .productVariantId(entity.getProductVariantId())
                .offerId(entity.getOfferId())
                .valueString(entity.getValueString())
                .valueText(entity.getValueText())
                .valueInteger(entity.getValueInteger())
                .valueDecimal(entity.getValueDecimal())
                .valueBoolean(entity.getValueBoolean())
                .valueDate(entity.getValueDate())
                .valueTimestamp(entity.getValueTimestamp())
                .valueJson(entity.getValueJson())
                .effectiveFrom(entity.getEffectiveFrom())
                .effectiveTo(entity.getEffectiveTo())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
