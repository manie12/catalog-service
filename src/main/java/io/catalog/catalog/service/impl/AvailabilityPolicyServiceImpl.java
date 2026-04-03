package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.AvailabilityMode;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.AvailabilityPolicy.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.AvailabilityPolicyEntity;
import io.catalog.catalog.repository.AvailabilityPolicyRepository;
import io.catalog.catalog.service.AvailabilityPolicyService;
import io.catalog.catalog.util.AvailabilityPolicyValidator;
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
public class AvailabilityPolicyServiceImpl implements AvailabilityPolicyService {

    private final SharedUtils sharedUtils;
    private final AvailabilityPolicyRepository repository;
    private final ReactiveTx reactiveTx;
    private final AvailabilityPolicyValidator validator;
    private final DatabaseClient db;

    public AvailabilityPolicyServiceImpl(SharedUtils sharedUtils,
                                         AvailabilityPolicyRepository repository,
                                         ReactiveTx reactiveTx,
                                         AvailabilityPolicyValidator validator,
                                         DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<AvailabilityPolicyResponse> createPolicy(String requestId, AvailabilityPolicyCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.AVAILABILITY_POLICY_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertPolicy(request, code, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createPolicy] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createPolicy] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createPolicy] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<AvailabilityPolicyEntity> insertPolicy(AvailabilityPolicyCreateRequest r, String code,
                                                         RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO availability_policies
                    (code, name, availability_mode, description,
                     source_domain, source_reference,
                     sale_start_at, sale_end_at,
                     usage_start_at, usage_end_at,
                     condition_expression, status,
                     created_at, updated_at)
                VALUES
                    (:code, :name,
                     CAST(:availabilityMode AS availability_mode_enum),
                     :description, :sourceDomain, :sourceReference,
                     :saleStartAt, :saleEndAt,
                     :usageStartAt, :usageEndAt,
                     :conditionExpression,
                     CAST(:status AS record_status),
                     :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("availabilityMode", r.getAvailabilityMode().name())
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("sourceDomain", nvl(sharedUtils.normalizeText(r.getSourceDomain())))
                .bind("sourceReference", nvl(sharedUtils.normalizeText(r.getSourceReference())))
                .bind("saleStartAt", r.getSaleStartAt() != null
                        ? r.getSaleStartAt() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("saleEndAt", r.getSaleEndAt() != null
                        ? r.getSaleEndAt() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("usageStartAt", r.getUsageStartAt() != null
                        ? r.getUsageStartAt() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("usageEndAt", r.getUsageEndAt() != null
                        ? r.getUsageEndAt() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("conditionExpression", r.getConditionExpression() != null
                        ? r.getConditionExpression() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("status", status.name())
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<AvailabilityPolicyResponse> updatePolicy(String requestId, UUID id, AvailabilityPolicyUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.AVAILABILITY_POLICY_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updatePolicy(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updatePolicy] requestId={} id={}", requestId, id))
                .doOnSuccess(r -> log.info("[updatePolicy] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[updatePolicy] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<AvailabilityPolicyEntity> updatePolicy(AvailabilityPolicyEntity existing,
                                                         AvailabilityPolicyUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();
        AvailabilityMode mode = r.getAvailabilityMode() != null ? r.getAvailabilityMode() : existing.getAvailabilityMode();

        return db.sql("""
                UPDATE availability_policies
                SET name                 = :name,
                    availability_mode    = CAST(:availabilityMode AS availability_mode_enum),
                    description          = :description,
                    source_domain        = :sourceDomain,
                    source_reference     = :sourceReference,
                    sale_start_at        = :saleStartAt,
                    sale_end_at          = :saleEndAt,
                    usage_start_at       = :usageStartAt,
                    usage_end_at         = :usageEndAt,
                    condition_expression = :conditionExpression,
                    status               = CAST(:status AS record_status),
                    updated_at           = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("name", nvl(sharedUtils.normalizeText(r.getName()), existing.getName()))
                .bind("availabilityMode", mode.name())
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("sourceDomain", nvl(sharedUtils.normalizeText(r.getSourceDomain())))
                .bind("sourceReference", nvl(sharedUtils.normalizeText(r.getSourceReference())))
                .bind("saleStartAt", r.getSaleStartAt() != null
                        ? r.getSaleStartAt() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("saleEndAt", r.getSaleEndAt() != null
                        ? r.getSaleEndAt() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("usageStartAt", r.getUsageStartAt() != null
                        ? r.getUsageStartAt() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("usageEndAt", r.getUsageEndAt() != null
                        ? r.getUsageEndAt() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("conditionExpression", r.getConditionExpression() != null
                        ? r.getConditionExpression() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("status", status.name())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<AvailabilityPolicyResponse> getPolicy(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getPolicy] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getPolicy] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private AvailabilityPolicyEntity mapRow(Row row) {
        return AvailabilityPolicyEntity.builder()
                .id(row.get("id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .availabilityMode(AvailabilityMode.valueOf(row.get("availability_mode", String.class)))
                .description(row.get("description", String.class))
                .sourceDomain(row.get("source_domain", String.class))
                .sourceReference(row.get("source_reference", String.class))
                .saleStartAt(row.get("sale_start_at", OffsetDateTime.class))
                .saleEndAt(row.get("sale_end_at", OffsetDateTime.class))
                .usageStartAt(row.get("usage_start_at", OffsetDateTime.class))
                .usageEndAt(row.get("usage_end_at", OffsetDateTime.class))
                .conditionExpression(row.get("condition_expression", String.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private AvailabilityPolicyResponse toResponse(AvailabilityPolicyEntity e) {
        return AvailabilityPolicyResponse.builder()
                .id(e.getId()).code(e.getCode()).name(e.getName())
                .availabilityMode(e.getAvailabilityMode()).description(e.getDescription())
                .sourceDomain(e.getSourceDomain()).sourceReference(e.getSourceReference())
                .saleStartAt(e.getSaleStartAt()).saleEndAt(e.getSaleEndAt())
                .usageStartAt(e.getUsageStartAt()).usageEndAt(e.getUsageEndAt())
                .conditionExpression(e.getConditionExpression())
                .status(e.getStatus()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt())
                .build();
    }

    private String nvl(String value) {
        return value != null ? value : "";
    }

    private String nvl(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
