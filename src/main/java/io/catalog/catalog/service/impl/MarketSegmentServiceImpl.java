package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.MarketSegment.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.MarketSegmentEntity;
import io.catalog.catalog.repository.MarketSegmentRepository;
import io.catalog.catalog.service.MarketSegmentService;
import io.catalog.catalog.util.MarketSegmentValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class MarketSegmentServiceImpl implements MarketSegmentService {
    private final SharedUtils sharedUtils;
    private final MarketSegmentRepository repository;
    private final ReactiveTx reactiveTx;
    private final MarketSegmentValidator validator;
    private final DatabaseClient db;

    public MarketSegmentServiceImpl(SharedUtils sharedUtils, MarketSegmentRepository repository,
                                    ReactiveTx reactiveTx, MarketSegmentValidator validator, DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<MarketSegmentResponse> createSegment(String requestId, MarketSegmentCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.MARKET_SEGMENT_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;
        int sortOrder = request.getSortOrder() != null ? request.getSortOrder() : 0;

        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertSegment(code, request, status, sortOrder, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createSegment] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createSegment] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createSegment] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<MarketSegmentEntity> insertSegment(String code, MarketSegmentCreateRequest r,
                                                    RecordStatus status, int sortOrder, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO market_segments (code, name, description, status, sort_order, created_at, updated_at)
                VALUES (:code, :name, :description, CAST(:status AS record_status), :sortOrder, :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("description", sharedUtils.normalizeText(r.getDescription()) != null
                        ? sharedUtils.normalizeText(r.getDescription()) : "")
                .bind("status", status.name())
                .bind("sortOrder", sortOrder)
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<MarketSegmentResponse> updateSegment(String requestId, UUID id, MarketSegmentUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.MARKET_SEGMENT_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updateSegment(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateSegment] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateSegment] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<MarketSegmentEntity> updateSegment(MarketSegmentEntity e, MarketSegmentUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : e.getStatus();
        int sortOrder = r.getSortOrder() != null ? r.getSortOrder() : e.getSortOrder();
        String name = sharedUtils.normalizeText(r.getName()) != null
                ? sharedUtils.normalizeText(r.getName()) : e.getName();
        String description = sharedUtils.normalizeText(r.getDescription()) != null
                ? sharedUtils.normalizeText(r.getDescription()) : "";

        return db.sql("""
                UPDATE market_segments
                SET name = :name, description = :description,
                    status = CAST(:status AS record_status),
                    sort_order = :sortOrder, updated_at = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("name", name)
                .bind("description", description)
                .bind("status", status.name())
                .bind("sortOrder", sortOrder)
                .bind("updatedAt", now)
                .bind("id", e.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<MarketSegmentResponse> getSegment(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getSegment] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getSegment] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private MarketSegmentEntity mapRow(io.r2dbc.spi.Row row) {
        return MarketSegmentEntity.builder()
                .id(row.get("id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .description(row.get("description", String.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .sortOrder(row.get("sort_order", Integer.class))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private MarketSegmentResponse toResponse(MarketSegmentEntity e) {
        return MarketSegmentResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .description(e.getDescription()).status(e.getStatus()).sortOrder(e.getSortOrder())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
