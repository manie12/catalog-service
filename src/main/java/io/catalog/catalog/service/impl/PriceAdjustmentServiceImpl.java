package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.AdjustmentType;
import io.catalog.catalog.datatype.AdjustmentValueType;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.PriceAdjustment.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.PriceAdjustmentEntity;
import io.catalog.catalog.repository.PriceAdjustmentRepository;
import io.catalog.catalog.service.PriceAdjustmentService;
import io.catalog.catalog.util.PriceAdjustmentValidator;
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
public class PriceAdjustmentServiceImpl implements PriceAdjustmentService {

    private final PriceAdjustmentRepository repository;
    private final ReactiveTx reactiveTx;
    private final PriceAdjustmentValidator validator;
    private final DatabaseClient db;

    public PriceAdjustmentServiceImpl(PriceAdjustmentRepository repository,
                                      ReactiveTx reactiveTx,
                                      PriceAdjustmentValidator validator,
                                      DatabaseClient db) {
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<PriceAdjustmentResponse> createAdjustment(String requestId, PriceAdjustmentCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_ADJUSTMENT_REQUEST_REQUIRED));
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return validator.validatePriceRule(request.getPriceRuleId())
                .then(Mono.defer(() -> reactiveTx.required(() -> insertAdjustment(request, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createAdjustment] requestId={} ruleId={}", requestId, request.getPriceRuleId()))
                .doOnSuccess(r -> log.info("[createAdjustment] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createAdjustment] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<PriceAdjustmentEntity> insertAdjustment(PriceAdjustmentCreateRequest r,
                                                          RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO price_adjustments
                    (price_rule_id, adjustment_type, value_type,
                     adjustment_value, adjustment_name, reason_code,
                     condition_expression, priority,
                     effective_from, effective_to,
                     status, created_at, updated_at)
                VALUES
                    (:priceRuleId,
                     CAST(:adjustmentType AS adjustment_type_enum),
                     CAST(:valueType AS adjustment_value_type_enum),
                     :adjustmentValue, :adjustmentName, :reasonCode,
                     :conditionExpression, :priority,
                     :effectiveFrom, :effectiveTo,
                     CAST(:status AS record_status), :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("priceRuleId", r.getPriceRuleId())
                .bind("adjustmentType", r.getAdjustmentType().name())
                .bind("valueType", r.getValueType().name())
                .bind("adjustmentValue", r.getAdjustmentValue())
                .bind("adjustmentName", r.getAdjustmentName())
                .bind("reasonCode", r.getReasonCode() != null
                        ? r.getReasonCode() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("conditionExpression", r.getConditionExpression() != null
                        ? r.getConditionExpression() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("priority", r.getPriority() != null ? r.getPriority() : 100)
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("status", status.name())
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<PriceAdjustmentResponse> updateAdjustment(String requestId, UUID id,
                                                           PriceAdjustmentUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_ADJUSTMENT_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updateAdjustment(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateAdjustment] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateAdjustment] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<PriceAdjustmentEntity> updateAdjustment(PriceAdjustmentEntity existing,
                                                          PriceAdjustmentUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        AdjustmentType adjType = r.getAdjustmentType() != null ? r.getAdjustmentType() : existing.getAdjustmentType();
        AdjustmentValueType valType = r.getValueType() != null ? r.getValueType() : existing.getValueType();
        BigDecimal adjValue = r.getAdjustmentValue() != null ? r.getAdjustmentValue() : existing.getAdjustmentValue();
        String adjName = r.getAdjustmentName() != null ? r.getAdjustmentName() : existing.getAdjustmentName();
        int priority = r.getPriority() != null ? r.getPriority() : existing.getPriority();
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();

        return db.sql("""
                UPDATE price_adjustments
                SET adjustment_type      = CAST(:adjustmentType AS adjustment_type_enum),
                    value_type           = CAST(:valueType AS adjustment_value_type_enum),
                    adjustment_value     = :adjustmentValue,
                    adjustment_name      = :adjustmentName,
                    reason_code          = :reasonCode,
                    condition_expression = :conditionExpression,
                    priority             = :priority,
                    effective_from       = :effectiveFrom,
                    effective_to         = :effectiveTo,
                    status               = CAST(:status AS record_status),
                    updated_at           = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("adjustmentType", adjType.name())
                .bind("valueType", valType.name())
                .bind("adjustmentValue", adjValue)
                .bind("adjustmentName", adjName)
                .bind("reasonCode", r.getReasonCode() != null
                        ? r.getReasonCode() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("conditionExpression", r.getConditionExpression() != null
                        ? r.getConditionExpression() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("priority", priority)
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("status", status.name())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<PriceAdjustmentResponse> getAdjustment(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getAdjustment] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getAdjustment] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private PriceAdjustmentEntity mapRow(Row row) {
        return PriceAdjustmentEntity.builder()
                .id(row.get("id", UUID.class))
                .priceRuleId(row.get("price_rule_id", UUID.class))
                .adjustmentType(AdjustmentType.valueOf(row.get("adjustment_type", String.class)))
                .valueType(AdjustmentValueType.valueOf(row.get("value_type", String.class)))
                .adjustmentValue(row.get("adjustment_value", BigDecimal.class))
                .adjustmentName(row.get("adjustment_name", String.class))
                .reasonCode(row.get("reason_code", String.class))
                .conditionExpression(row.get("condition_expression", String.class))
                .priority(row.get("priority", Integer.class))
                .effectiveFrom(row.get("effective_from", OffsetDateTime.class))
                .effectiveTo(row.get("effective_to", OffsetDateTime.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private PriceAdjustmentResponse toResponse(PriceAdjustmentEntity e) {
        return PriceAdjustmentResponse.builder()
                .id(e.getId()).priceRuleId(e.getPriceRuleId())
                .adjustmentType(e.getAdjustmentType()).valueType(e.getValueType())
                .adjustmentValue(e.getAdjustmentValue()).adjustmentName(e.getAdjustmentName())
                .reasonCode(e.getReasonCode()).conditionExpression(e.getConditionExpression())
                .priority(e.getPriority()).effectiveFrom(e.getEffectiveFrom()).effectiveTo(e.getEffectiveTo())
                .status(e.getStatus()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt())
                .build();
    }
}
