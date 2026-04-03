package io.catalog.catalog.service.impl;

import io.catalog.catalog.config.ReactiveTx;
import io.catalog.catalog.datatype.CatalogErrorType;
import io.catalog.catalog.datatype.RecordStatus;
import io.catalog.catalog.dto.pojo.PriceList.*;
import io.catalog.catalog.exception.CatalogException;
import io.catalog.catalog.model.PriceListEntity;
import io.catalog.catalog.repository.PriceListRepository;
import io.catalog.catalog.service.PriceListService;
import io.catalog.catalog.util.PriceListValidator;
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
public class PriceListServiceImpl implements PriceListService {

    private final SharedUtils sharedUtils;
    private final PriceListRepository repository;
    private final ReactiveTx reactiveTx;
    private final PriceListValidator validator;
    private final DatabaseClient db;

    public PriceListServiceImpl(SharedUtils sharedUtils, PriceListRepository repository,
                                ReactiveTx reactiveTx, PriceListValidator validator,
                                DatabaseClient db) {
        this.sharedUtils = sharedUtils;
        this.repository = repository;
        this.reactiveTx = reactiveTx;
        this.validator = validator;
        this.db = db;
    }

    @Override
    public Mono<PriceListResponse> createPriceList(String requestId, PriceListCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = request.getStatus() != null ? request.getStatus() : RecordStatus.ACTIVE;

        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> insertPriceList(request, code, status, now))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createPriceList] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createPriceList] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createPriceList] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    private Mono<PriceListEntity> insertPriceList(PriceListCreateRequest r, String code,
                                                   RecordStatus status, OffsetDateTime now) {
        return db.sql("""
                INSERT INTO price_lists
                    (code, name, channel_id, market_segment_id, currency_code,
                     status, priority, effective_from, effective_to, notes,
                     created_at, updated_at)
                VALUES
                    (:code, :name, :channelId, :marketSegmentId, :currencyCode,
                     CAST(:status AS record_status), :priority,
                     :effectiveFrom, :effectiveTo, :notes,
                     :createdAt, :updatedAt)
                RETURNING *
                """)
                .bind("code", code)
                .bind("name", sharedUtils.normalizeText(r.getName()))
                .bind("channelId", r.getChannelId() != null
                        ? r.getChannelId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("marketSegmentId", r.getMarketSegmentId() != null
                        ? r.getMarketSegmentId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("currencyCode", r.getCurrencyCode())
                .bind("status", status.name())
                .bind("priority", r.getPriority() != null ? r.getPriority() : 100)
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("notes", r.getNotes() != null
                        ? r.getNotes() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("createdAt", now)
                .bind("updatedAt", now)
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<PriceListResponse> updatePriceList(String requestId, UUID id, PriceListUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.PRICE_LIST_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> updatePriceList(e, request))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updatePriceList] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updatePriceList] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private Mono<PriceListEntity> updatePriceList(PriceListEntity existing, PriceListUpdateRequest r) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        RecordStatus status = r.getStatus() != null ? r.getStatus() : existing.getStatus();
        String currencyCode = r.getCurrencyCode() != null ? r.getCurrencyCode() : existing.getCurrencyCode();
        int priority = r.getPriority() != null ? r.getPriority() : existing.getPriority();

        return db.sql("""
                UPDATE price_lists
                SET name              = :name,
                    channel_id        = :channelId,
                    market_segment_id = :marketSegmentId,
                    currency_code     = :currencyCode,
                    status            = CAST(:status AS record_status),
                    priority          = :priority,
                    effective_from    = :effectiveFrom,
                    effective_to      = :effectiveTo,
                    notes             = :notes,
                    updated_at        = :updatedAt
                WHERE id = :id
                RETURNING *
                """)
                .bind("name", nvl(sharedUtils.normalizeText(r.getName()), existing.getName()))
                .bind("channelId", r.getChannelId() != null
                        ? r.getChannelId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("marketSegmentId", r.getMarketSegmentId() != null
                        ? r.getMarketSegmentId() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("currencyCode", currencyCode)
                .bind("status", status.name())
                .bind("priority", priority)
                .bind("effectiveFrom", r.getEffectiveFrom() != null
                        ? r.getEffectiveFrom() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("effectiveTo", r.getEffectiveTo() != null
                        ? r.getEffectiveTo() : Parameters.inOut(R2dbcType.TIMESTAMP_WITH_TIME_ZONE))
                .bind("notes", r.getNotes() != null
                        ? r.getNotes() : Parameters.inOut(R2dbcType.VARCHAR))
                .bind("updatedAt", now)
                .bind("id", existing.getId())
                .map((row, meta) -> mapRow(row))
                .one();
    }

    @Override
    public Mono<PriceListResponse> getPriceList(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getPriceList] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getPriceList] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private PriceListEntity mapRow(Row row) {
        return PriceListEntity.builder()
                .id(row.get("id", UUID.class))
                .code(row.get("code", String.class))
                .name(row.get("name", String.class))
                .channelId(row.get("channel_id", UUID.class))
                .marketSegmentId(row.get("market_segment_id", UUID.class))
                .currencyCode(row.get("currency_code", String.class))
                .status(RecordStatus.valueOf(row.get("status", String.class)))
                .priority(row.get("priority", Integer.class))
                .effectiveFrom(row.get("effective_from", OffsetDateTime.class))
                .effectiveTo(row.get("effective_to", OffsetDateTime.class))
                .notes(row.get("notes", String.class))
                .createdAt(row.get("created_at", OffsetDateTime.class))
                .updatedAt(row.get("updated_at", OffsetDateTime.class))
                .build();
    }

    private PriceListResponse toResponse(PriceListEntity e) {
        return PriceListResponse.builder()
                .id(e.getId()).code(e.getCode()).name(e.getName())
                .channelId(e.getChannelId()).marketSegmentId(e.getMarketSegmentId())
                .currencyCode(e.getCurrencyCode()).status(e.getStatus()).priority(e.getPriority())
                .effectiveFrom(e.getEffectiveFrom()).effectiveTo(e.getEffectiveTo())
                .notes(e.getNotes()).createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt())
                .build();
    }

    private String nvl(String value, String fallback) {
        return value != null ? value : fallback;
    }
}
