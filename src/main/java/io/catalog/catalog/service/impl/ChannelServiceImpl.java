package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.Channel.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.ChannelEntity;
import io.catalog.catalog.repository.ChannelRepository;
import io.catalog.catalog.service.ChannelService;
import io.catalog.catalog.util.ChannelValidator;
import io.catalog.catalog.util.SharedUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j @Service
public class ChannelServiceImpl implements ChannelService {
    private final SharedUtils sharedUtils;
    private final ChannelRepository repository;
    private final ReactiveTx reactiveTx;
    private final ChannelValidator validator;
    private final DatabaseClient db;

    public ChannelServiceImpl(SharedUtils sharedUtils, ChannelRepository repository,
                              ReactiveTx reactiveTx, ChannelValidator validator, DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<ChannelResponse> createChannel(String requestId, ChannelCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.CHANNEL_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;
        int sortOrder = request.getSortOrder() != null ? request.getSortOrder() : 0;

        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertChannel(code, request, status, sortOrder, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createChannel] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createChannel] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createChannel] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<ChannelEntity> insertChannel(String code, ChannelCreateRequest r,
                                              RecordStatus status, int sortOrder, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO channels (code, name, description, status, sort_order, created_at, updated_at)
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
                .map((row, meta) -> ChannelEntity.builder()
                        .id(row.get("id", UUID.class))
                        .code(row.get("code", String.class))
                        .name(row.get("name", String.class))
                        .description(row.get("description", String.class))
                        .status(RecordStatus.valueOf(row.get("status", String.class)))
                        .sortOrder(row.get("sort_order", Integer.class))
                        .createdAt(row.get("created_at", OffsetDateTime.class))
                        .updatedAt(row.get("updated_at", OffsetDateTime.class))
                        .build())
                .one();
    }

    @Override
    public Mono<ChannelResponse> updateChannel(String requestId, UUID id, ChannelUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.CHANNEL_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updateChannel(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateChannel] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateChannel] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<ChannelEntity> updateChannel(ChannelEntity e, ChannelUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : e.getStatus();
        int sortOrder = r.getSortOrder() != null ? r.getSortOrder() : e.getSortOrder();

        return db.sql("""
                UPDATE channels
                SET name = :name, description = :description,
                    status = CAST(:status AS record_status),
                    sort_order = :sortOrder, updated_at = :updatedAt
                WHERE id = :idRETURNING *
                """)
                .bind("name", sharedUtils.normalizeText(r.getName()) != null
                        ? sharedUtils.normalizeText(r.getName()) : e.getName())
                .bind("description", sharedUtils.normalizeText(r.getDescription()) != null
                        ? sharedUtils.normalizeText(r.getDescription()) : "")
                .bind("status", status.name())
                .bind("sortOrder", sortOrder)
                .bind("updatedAt", now)
                .bind("id", e.getId())
                .map((row, meta) -> ChannelEntity.builder()
                        .id(row.get("id", UUID.class))
                        .code(row.get("code", String.class))
                        .name(row.get("name", String.class))
                        .description(row.get("description", String.class))
                        .status(RecordStatus.valueOf(row.get("status", String.class)))
                        .sortOrder(row.get("sort_order", Integer.class))
                        .createdAt(row.get("created_at", OffsetDateTime.class))
                        .updatedAt(row.get("updated_at", OffsetDateTime.class))
                        .build())
                .one();
    }

    @Override
    public Mono<ChannelResponse> getChannel(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getChannel] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getChannel] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private ChannelResponse toResponse(ChannelEntity e) {
        return ChannelResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .description(e.getDescription()).status(e.getStatus()).sortOrder(e.getSortOrder())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
