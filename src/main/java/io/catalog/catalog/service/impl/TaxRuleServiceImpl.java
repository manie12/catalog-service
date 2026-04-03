package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.datatype.TaxApplicationMode;
import io.catalog.catalog.dto.pojo.TaxRule.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.TaxRuleEntity;
import io.catalog.catalog.repository.TaxRuleRepository;
import io.catalog.catalog.service.TaxRuleService;
import io.catalog.catalog.util.SharedUtils;
import io.catalog.catalog.util.TaxRuleValidator;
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
public class TaxRuleServiceImpl implements TaxRuleService {

    private final SharedUtils sharedUtils;
    private final TaxRuleRepository repository;
    private final ReactiveTx reactiveTx;
    private final TaxRuleValidator validator;
    private final DatabaseClient db;

    public TaxRuleServiceImpl(SharedUtils sharedUtils, TaxRuleRepository repository,
                              ReactiveTx reactiveTx, TaxRuleValidator validator,
                              DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<TaxRuleResponse> createTaxRule(String requestId, TaxRuleCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return validator.ensureUniqueCode(code, null)
                .then(validator.validateTaxClass(request.getTaxClassId()))
                .then(Mono.defer(() -> reactiveTx.required(() -> insertTaxRule(request, code, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createTaxRule] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createTaxRule] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createTaxRule] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<TaxRuleEntity> insertTaxRule(TaxRuleCreateRequest r, String code,
                                               RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO tax_rules
                    (code, name, tax_class_id,
                     country_code, region_code, city_code,
                     tax_rate, application_mode,
                     channel_id, market_segment_id,
                     effective_from, effective_to,
                     priority, condition_expression,
                     status, created_at, updated_at)
                VALUES
                    (:code, :name, :taxClassId,
                     :countryCode, :regionCode, :cityCode,
                     :taxRate,
                     CAST(:applicationMode AS tax_application_mode_enum),
                     :channelId, :marketSegmentId,
                     :effectiveFrom, :effectiveTo,
                     :priority, :conditionExpression,
                     CAST(:status AS record_status),
                     :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("taxClassId", r.getTaxClassId())
                .bind("countryCode", r.getCountryCode() != null
                        ? r.getCountryCode() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("regionCode", r.getRegionCode() != null
                        ? r.getRegionCode() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("cityCode", r.getCityCode() != null
                        ? r.getCityCode() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("taxRate", r.getTaxRate())
                .bind("applicationMode", r.getApplicationMode().name())
                .bind("channelId", r.getChannelId() != null
                        ? r.getChannelId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("marketSegmentId", r.getMarketSegmentId() != null
                        ? r.getMarketSegmentId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("priority", r.getPriority() != null ? r.getPriority() : 100)
                .bind("conditionExpression", r.getConditionExpression() != null
                        ? r.getConditionExpression() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("status", status.name())
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<TaxRuleResponse> updateTaxRule(String requestId, UUID id, TaxRuleUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_RULE_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updateTaxRule(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateTaxRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateTaxRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<TaxRuleEntity> updateTaxRule(TaxRuleEntity existing, TaxRuleUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        UUID taxClassId = r.getTaxClassId() != null ? r.getTaxClassId() : existing.getTaxClassId();
        BigDecimal taxRate = r.getTaxRate() != null ? r.getTaxRate() : existing.getTaxRate();
        TaxApplicationMode appMode = r.getApplicationMode() != null ? r.getApplicationMode() : existing.getApplicationMode();
        int priority = r.getPriority() != null ? r.getPriority() : existing.getPriority();
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();
        String regionCode = r.getRegionCode() != null ? r.getRegionCode() : existing.getRegionCode();
        String cityCode = r.getCityCode() != null ? r.getCityCode() : existing.getCityCode();
        String condExpr = r.getConditionExpression() != null ? r.getConditionExpression() : existing.getConditionExpression();

        return db.sql("""
                UPDATE tax_rules
                SET name                 = :name,
                    tax_class_id         = :taxClassId,
                    region_code          = :regionCode,
                    city_code            = :cityCode,
                    tax_rate             = :taxRate,
                    application_mode     = CAST(:applicationMode AS tax_application_mode_enum),
                    channel_id           = :channelId,
                    market_segment_id    = :marketSegmentId,
                    effective_from       = :effectiveFrom,
                    effective_to         = :effectiveTo,
                    priority             = :priority,
                    condition_expression = :conditionExpression,
                    status               = CAST(:status AS record_status),
                    updated_at           = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("name", nvl(sharedUtils.normalizeText(r.getName()), existing.getName()))
                .bind("taxClassId", taxClassId)
                .bind("regionCode", regionCode != null
                        ? regionCode : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("cityCode", cityCode != null
                        ? cityCode : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("taxRate", taxRate)
                .bind("applicationMode", appMode.name())
                .bind("channelId", r.getChannelId() != null
                        ? r.getChannelId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("marketSegmentId", r.getMarketSegmentId() != null
                        ? r.getMarketSegmentId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("priority", priority)
                .bind("conditionExpression", condExpr != null
                        ? condExpr : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("status", status.name())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<TaxRuleResponse> getTaxRule(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getTaxRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getTaxRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private TaxRuleEntity mapRow(Row row) {
        return TaxRuleEntity.builder()
                .id(row.get("id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .taxClassId(row.get("tax_class_id", UUID.class))
                .countryCode(row.get("country_code", String.class))
                .regionCode(row.get("region_code", String.class))
                .cityCode(row.get("city_code", String.class))
                .taxRate(row.get("tax_rate", BigDecimal.class))
                .applicationMode(TaxApplicationMode.valueOf(row.get("application_mode", String.class)))
                .channelId(row.get("channel_id", UUID.class))
                .marketSegmentId(row.get("market_segment_id", UUID.class))
                .effectiveFrom(row.get("effective_from", OffsetDateTime.class))
                .effectiveTo(row.get("effective_to", OffsetDateTime.class))
                .priority(row.get("priority", Integer.class))
                .conditionExpression(row.get("condition_expression", String.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private TaxRuleResponse toResponse(TaxRuleEntity e) {
        return TaxRuleResponse.builder()
                .id(e.getId()).code(e.getCode()).name(e.getName())
                .taxClassId(e.getTaxClassId()).countryCode(e.getCountryCode())
                .regionCode(e.getRegionCode()).cityCode(e.getCityCode())
                .taxRate(e.getTaxRate()).applicationMode(e.getApplicationMode())
                .channelId(e.getChannelId()).marketSegmentId(e.getMarketSegmentId())
                .effectiveFrom(e.getEffectiveFrom()).effectiveTo(e.getEffectiveTo())
                .priority(e.getPriority()).conditionExpression(e.getConditionExpression())
                .status(e.getStatus()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt())
                .build();
    }

    private String nvl(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
