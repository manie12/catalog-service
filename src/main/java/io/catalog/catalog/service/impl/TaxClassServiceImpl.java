package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.TaxClass.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.TaxClassEntity;
import io.catalog.catalog.repository.TaxClassRepository;
import io.catalog.catalog.service.TaxClassService;
import io.catalog.catalog.util.SharedUtils;
import io.catalog.catalog.util.TaxClassValidator;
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
public class TaxClassServiceImpl implements TaxClassService {

    private final SharedUtils sharedUtils;
    private final TaxClassRepository repository;
    private final ReactiveTx reactiveTx;
    private final TaxClassValidator validator;
    private final DatabaseClient db;

    public TaxClassServiceImpl(SharedUtils sharedUtils, TaxClassRepository repository,
                               ReactiveTx reactiveTx, TaxClassValidator validator,
                               DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<TaxClassResponse> createTaxClass(String requestId, TaxClassCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_CLASS_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertTaxClass(request, code, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createTaxClass] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createTaxClass] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createTaxClass] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<TaxClassEntity> insertTaxClass(TaxClassCreateRequest r, String code,
                                                 RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO tax_classes
                    (code, name, description, status, created_at, updated_at)
                VALUES
                    (:code, :name, :description,
                     CAST(:status AS record_status),
                     :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("status", status.name())
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<TaxClassResponse> updateTaxClass(String requestId, UUID id, TaxClassUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.TAX_CLASS_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updateTaxClass(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateTaxClass] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateTaxClass] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<TaxClassEntity> updateTaxClass(TaxClassEntity existing, TaxClassUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();

        return db.sql("""
                UPDATE tax_classes
                SET name        = :name,
                    description = :description,
                    status      = CAST(:status AS record_status),
                    updated_at  = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("name", nvl(sharedUtils.normalizeText(r.getName()), existing.getName()))
                .bind("description", nvl(sharedUtils.normalizeText(r.getDescription())))
                .bind("status", status.name())
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<TaxClassResponse> getTaxClass(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getTaxClass] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getTaxClass] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private TaxClassEntity mapRow(Row row) {
        return TaxClassEntity.builder()
                .id(row.get("id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .description(row.get("description", String.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private TaxClassResponse toResponse(TaxClassEntity e) {
        return TaxClassResponse.builder()
                .id(e.getId()).code(e.getCode()).name(e.getName())
                .description(e.getDescription()).status(e.getStatus())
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
