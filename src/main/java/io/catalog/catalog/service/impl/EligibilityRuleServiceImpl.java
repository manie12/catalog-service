package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.EligibilityOperator;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.EligibilityRule.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.EligibilityRuleEntity;
import io.catalog.catalog.repository.EligibilityRuleRepository;
import io.catalog.catalog.service.EligibilityRuleService;
import io.catalog.catalog.util.EligibilityRuleValidator;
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
public class EligibilityRuleServiceImpl implements EligibilityRuleService {

    private final SharedUtils sharedUtils;
    private final EligibilityRuleRepository repository;
    private final ReactiveTx reactiveTx;
    private final EligibilityRuleValidator validator;
    private final DatabaseClient db;

    public EligibilityRuleServiceImpl(SharedUtils sharedUtils,
                                      EligibilityRuleRepository repository,
                                      ReactiveTx reactiveTx,
                                      EligibilityRuleValidator validator,
                                      DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<EligibilityRuleResponse> createRule(String requestId, EligibilityRuleCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_RULE_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertRule(request, code, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createRule] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createRule] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createRule] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<EligibilityRuleEntity> insertRule(EligibilityRuleCreateRequest r, String code,
                                                    RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO eligibility_rules
                    (code, name, description, fact_name,
                     operator, comparison_value, priority,
                     status, effective_from, effective_to,
                     created_at, updated_at)
                VALUES
                    (:code, :name, :description, :factName,
                     CAST(:operator AS eligibility_operator_enum),
                     CAST(:comparisonValue AS jsonb),
                     :priority,
                     CAST(:status AS record_status),
                     :effectiveFrom, :effectiveTo,
                     :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("factName", r.getFactName())
                .bind("operator", r.getOperator().name())
                .bind("comparisonValue", r.getComparisonValue() != null
                        ? r.getComparisonValue() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("priority", r.getPriority() != null ? r.getPriority() : 100)
                .bind("status", status.name())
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
    public Mono<EligibilityRuleResponse> updateRule(String requestId, UUID id, EligibilityRuleUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.ELIGIBILITY_RULE_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updateRule(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<EligibilityRuleEntity> updateRule(EligibilityRuleEntity existing, EligibilityRuleUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        EligibilityOperator operator = r.getOperator() != null ? r.getOperator() : existing.getOperator();
        String comparisonValue = r.getComparisonValue() != null ? r.getComparisonValue() : existing.getComparisonValue();
        int priority = r.getPriority() != null ? r.getPriority() : existing.getPriority();
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();

        return db.sql("""
                UPDATE eligibility_rules
                SET name             = :name,
                    description      = :description,
                    operator         = CAST(:operator AS eligibility_operator_enum),
                    comparison_value = CAST(:comparisonValue AS jsonb),
                    priority         = :priority,
                    status           = CAST(:status AS record_status),
                    effective_from   = :effectiveFrom,
                    effective_to     = :effectiveTo,
                    updated_at       = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("name", nvl(sharedUtils.normalizeText(r.getName()), existing.getName()))
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("operator", operator.name())
                .bind("comparisonValue", comparisonValue != null
                        ? comparisonValue : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("priority", priority)
                .bind("status", status.name())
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
    public Mono<EligibilityRuleResponse> getRule(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getRule] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getRule] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private EligibilityRuleEntity mapRow(Row row) {
        return EligibilityRuleEntity.builder()
                .id(row.get("id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .description(row.get("description", String.class))
                .factName(row.get("fact_name", String.class))
                .operator(EligibilityOperator.valueOf(row.get("operator", String.class)))
                .comparisonValue(row.get("comparison_value", String.class))
                .priority(row.get("priority", Integer.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .effectiveFrom(row.get("effective_from", OffsetDateTime.class))
                .effectiveTo(row.get("effective_to", OffsetDateTime.class))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private EligibilityRuleResponse toResponse(EligibilityRuleEntity e) {
        return EligibilityRuleResponse.builder()
                .id(e.getId()).code(e.getCode()).name(e.getName())
                .description(e.getDescription()).factName(e.getFactName()).operator(e.getOperator())
                .comparisonValue(e.getComparisonValue()).priority(e.getPriority()).status(e.getStatus())
                .effectiveFrom(e.getEffectiveFrom()).effectiveTo(e.getEffectiveTo())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt())
                .build();
    }

    private String nvl(String value) {
        return value != null ? value : "";
    }

    private String nvl(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
