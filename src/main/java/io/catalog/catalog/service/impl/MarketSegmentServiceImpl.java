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

    public MarketSegmentServiceImpl(SharedUtils sharedUtils, MarketSegmentRepository repository, ReactiveTx reactiveTx, MarketSegmentValidator validator) {
        this.sharedUtils = sharedUtils; this.repository = repository; this.reactiveTx = reactiveTx; this.validator = validator;
    }

    @Override
    public Mono<MarketSegmentResponse> createSegment(String requestId, MarketSegmentCreateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.MARKET_SEGMENT_REQUEST_REQUIRED));
        String code = sharedUtils.normalizeCode(request.getCode());
        return validator.ensureUniqueCode(code, null)
                .then(Mono.defer(() -> reactiveTx.required(() -> repository.save(toNew(request, code)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[createSegment] requestId={} code={}", requestId, code))
                .doOnSuccess(r -> log.info("[createSegment] Success requestId={} id={}", requestId, r != null ? r.getId() : null))
                .doOnError(e -> log.error("[createSegment] Failed requestId={} error={}", requestId, e.getMessage(), e));
    }

    @Override
    public Mono<MarketSegmentResponse> updateSegment(String requestId, UUID id, MarketSegmentUpdateRequest request) {
        if (request == null) return Mono.error(CatalogException.of(CatalogErrorType.MARKET_SEGMENT_REQUEST_REQUIRED));
        return validator.load(id)
                .flatMap(e -> Mono.defer(() -> reactiveTx.required(() -> repository.save(applyUpdates(e, request)))))
                .map(this::toResponse)
                .doOnSubscribe(s -> log.info("[updateSegment] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[updateSegment] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    @Override
    public Mono<MarketSegmentResponse> getSegment(String requestId, UUID id) {
        return validator.load(id).map(this::toResponse)
                .doOnSubscribe(s -> log.info("[getSegment] requestId={} id={}", requestId, id))
                .doOnError(e -> log.error("[getSegment] Failed requestId={} id={} error={}", requestId, id, e.getMessage(), e));
    }

    private MarketSegmentEntity toNew(MarketSegmentCreateRequest r, String code) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return MarketSegmentEntity.builder().code(code).name(sharedUtils.normalizeText(r.getName()))
                .description(sharedUtils.normalizeText(r.getDescription()))
                .status(r.getStatus() != null ? r.getStatus() : RecordStatus.ACTIVE)
                .sortOrder(r.getSortOrder() != null ? r.getSortOrder() : 0).createdAt(now).updatedAt(now).build();
    }

    private MarketSegmentEntity applyUpdates(MarketSegmentEntity e, MarketSegmentUpdateRequest r) {
        e.setName(sharedUtils.normalizeText(r.getName())); e.setDescription(sharedUtils.normalizeText(r.getDescription()));
        if (r.getStatus() != null) e.setStatus(r.getStatus());
        if (r.getSortOrder() != null) e.setSortOrder(r.getSortOrder());
        e.setUpdatedAt(OffsetDateTime.now(ZoneOffset.UTC)); return e;
    }

    private MarketSegmentResponse toResponse(MarketSegmentEntity e) {
        return MarketSegmentResponse.builder().id(e.getId()).code(e.getCode()).name(e.getName())
                .description(e.getDescription()).status(e.getStatus()).sortOrder(e.getSortOrder())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt()).build();
    }
}
